package pl.wfa.client;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.epoll.Epoll;
import io.netty.channel.epoll.EpollEventLoopGroup;
import io.netty.channel.epoll.EpollSocketChannel;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.util.concurrent.DefaultThreadFactory;
import lombok.Builder;
import lombok.Getter;
import pl.wfa.client.handler.DefaultErrorHandler;
import pl.wfa.client.listener.ConnectionStateChangePacketListener;
import pl.wfa.client.listener.DisconnectPacketListener;
import pl.wfa.client.listener.EncryptionRequestPacketListener;
import pl.wfa.common.logger.LogManager;
import pl.wfa.common.netty.handler.CloneableHandler;
import pl.wfa.common.netty.handler.callback.CallbackHandler;
import pl.wfa.common.netty.handler.encoder.PacketDecoder;
import pl.wfa.common.netty.handler.encoder.PacketEncoder;
import pl.wfa.common.netty.handler.encoder.PacketLengthHandler;
import pl.wfa.common.netty.handler.encryption.DecryptionHandler;
import pl.wfa.common.netty.handler.encryption.EncryptionHandler;
import pl.wfa.common.netty.handler.event.EventHandler;
import pl.wfa.common.packet.Packet;
import org.greenrobot.eventbus.EventBus;
import pl.wfa.common.packet.impl.DisconnectPacket;
import pl.wfa.common.packet.impl.PrepareTCPChannelPacket;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ThreadFactory;
import java.util.stream.Collectors;

public class Client implements IClient {

    private static EventLoopGroup sharedEventLoopGroup;

    @Getter
    private static final String CLIENT_VERSION = getVersion();

    private String ip;
    private int port;
    private final UUID clientUniqueID;
    private final int workerGroupThreadCount;

    private final boolean useSharedEventLoopGroup;

    @Getter
    private ConnectionState connectionState = ConnectionState.PRE_AUTH;

    @Getter
    private Channel channel;
    private final LinkedHashMap<String, CloneableHandler> additionalTcpHandlers;

    private final List<Packet> packetsToSend = new ArrayList<>();

    @Builder
    public Client(String ip, int port, int workerGroupThreadCount, LinkedHashMap<String, CloneableHandler> additionalTcpHandlers, LinkedHashMap<String, CloneableHandler> additionalHttpHandlers, boolean enableDefaultErrorHandler, boolean useSharedEventLoopGroup) {
        this.clientUniqueID = UUID.randomUUID();
        this.ip = ip;
        this.port = port;
        this.workerGroupThreadCount = workerGroupThreadCount;
        this.additionalTcpHandlers = additionalTcpHandlers;
        this.useSharedEventLoopGroup = useSharedEventLoopGroup;

        if (enableDefaultErrorHandler) {
            this.additionalTcpHandlers.put("errorHandler", new DefaultErrorHandler());
        }

        EventBus.getDefault().register(new ConnectionStateChangePacketListener(this));
        EventBus.getDefault().register(new EncryptionRequestPacketListener(this));
        EventBus.getDefault().register(new DisconnectPacketListener(this));
    }

    @Override
    public CompletableFuture<Boolean> connect() {
        final boolean epoolAvailable = Epoll.isAvailable();

        final CompletableFuture<Boolean> clientCompletableFuture = new CompletableFuture<>();

        ThreadFactory workerFactory = new DefaultThreadFactory("hermes-worker", false);

        EventLoopGroup workerGroup = sharedEventLoopGroup == null ? sharedEventLoopGroup = epoolAvailable ? new EpollEventLoopGroup((workerGroupThreadCount), workerFactory) : new NioEventLoopGroup(workerGroupThreadCount, workerFactory) : sharedEventLoopGroup;
        if (!useSharedEventLoopGroup)
            workerGroup = epoolAvailable ? new EpollEventLoopGroup((workerGroupThreadCount), workerFactory) : new NioEventLoopGroup(workerGroupThreadCount, workerFactory);

        final ChannelFuture future = new Bootstrap().channel(epoolAvailable ? EpollSocketChannel.class : NioSocketChannel.class)
                .group(workerGroup)
                .handler(new ChannelInitializer<>() {
                    @Override
                    protected void initChannel(Channel channel) throws Exception {
                        channel.pipeline().addLast("packetLengthHandler", new PacketLengthHandler());
                        channel.pipeline().addLast("packetDecoder", new PacketDecoder());
                        channel.pipeline().addLast("packetEncoder", new PacketEncoder());
                        sortHandlers(additionalTcpHandlers).forEach((key, value) -> {
                            channel.pipeline().addLast(key, value instanceof CloneableHandler ? ((CloneableHandler) value).copy() : value);
                        });
                    }
                }).option(ChannelOption.SO_KEEPALIVE, true)
                .connect(ip, port).syncUninterruptibly();

        if (future.isSuccess()) {
            channel = future.channel();
            sendPacket(new PrepareTCPChannelPacket());
            clientCompletableFuture.complete(true);
        } else {
            LogManager.getLogger().error(String.format("Encountered exception when connecting to server: {%s}", future.cause().getMessage()));
            clientCompletableFuture.cancel(true);
        }

        return clientCompletableFuture;
    }

    @Override
    public CompletableFuture<Boolean> connect(String ip, int port) {

        this.ip = ip;
        this.port = port;

        final boolean epoolAvailable = Epoll.isAvailable();

        final CompletableFuture<Boolean> clientCompletableFuture = new CompletableFuture<>();

        ThreadFactory workerFactory = new DefaultThreadFactory("hermes-worker", true);

        final EventLoopGroup workerGroup = epoolAvailable ? new EpollEventLoopGroup((workerGroupThreadCount), workerFactory) : new NioEventLoopGroup(workerGroupThreadCount, workerFactory);

        final ChannelFuture future = new Bootstrap().channel(epoolAvailable ? EpollSocketChannel.class : NioSocketChannel.class)
                .group(workerGroup)
                .handler(new ChannelInitializer<>() {
                    @Override
                    protected void initChannel(Channel channel) throws Exception {
                        channel.pipeline().addLast("packetLengthHandler", new PacketLengthHandler());
                        channel.pipeline().addLast("packetDecoder", new PacketDecoder());
                        channel.pipeline().addLast("packetEncoder", new PacketEncoder());
                        sortHandlers(additionalTcpHandlers).forEach((key, value) -> {
                            channel.pipeline().addLast(key, value instanceof CloneableHandler ? ((CloneableHandler) value).copy() : value);
                        });
                    }
                }).option(ChannelOption.SO_KEEPALIVE, true)
                .connect(ip, port).syncUninterruptibly();

        if (future.isSuccess()) {
            channel = future.channel();
            sendPacket(new PrepareTCPChannelPacket());
            clientCompletableFuture.complete(true);
        } else {
            LogManager.getLogger().error(String.format("Encountered exception when connecting to server: {%s}", future.cause().getMessage()));
            clientCompletableFuture.cancel(true);
        }

        return clientCompletableFuture;
    }

    @Override
    public CompletableFuture<Boolean> disconnect() throws InterruptedException {
        final CompletableFuture<Boolean> disconnectFuture = new CompletableFuture<>();
        this.channel.disconnect().await();
        disconnectFuture.complete(true);
        return disconnectFuture;
    }

    private static LinkedHashMap<String, ChannelHandler> sortHandlers(Map<String, CloneableHandler> toSort) {
        return toSort.entrySet()
                .stream()
                .sorted(Comparator.comparingInt(e -> e.getValue().getPriority()))
                .collect(Collectors.toMap(Map.Entry::getKey,
                        Map.Entry::getValue,
                        (left, right) -> left,
                        LinkedHashMap::new));
    }

    @Override
    public UUID getUniqueId() {
        return clientUniqueID;
    }

    @Override
    public void sendPacket(Packet packet) {
        if (this.connectionState != ConnectionState.AUTHENTICATED && !packet.isSystemPacket()) {
            this.packetsToSend.add(packet);
            return;
        }
        packet.setClientUniqueId(getUniqueId());
        this.channel.writeAndFlush(packet);
    }

    @Override
    public void close() throws InterruptedException, ExecutionException {
        disconnect().get();
    }

    @Override
    public void enableEncryption(SecretKey secretKey) {
        if (this.channel.pipeline().get("decrypt") == null)
            this.channel.pipeline().addBefore("packetDecoder", "decrypt", new DecryptionHandler(secretKey));
        if (this.channel.pipeline().get("encrypt") == null)
            this.channel.pipeline().addBefore("packetDecoder", "encrypt", new EncryptionHandler(secretKey));
    }

    @Override
    public void setConnectionState(ConnectionState connectionState) {
        if (this.connectionState == connectionState) return;
        this.connectionState = connectionState;
        if (this.connectionState == ConnectionState.AUTHENTICATED && !packetsToSend.isEmpty()) {
            //LogManager.getLogger().info("Connection authenticated sending {} packets", packetsToSend.size());
            packetsToSend.forEach(this::sendPacket);
        }
    }

    private static String getVersion() {
        final Properties properties = new Properties();
        try {
            properties.load(Client.class.getClassLoader().getResourceAsStream("project.properties"));
        } catch (IOException e) {
            LogManager.getLogger().error("Could not find project.properties file!");
            throw new RuntimeException(e);
        }
        return properties.getProperty("version");
    }

    public static class ClientBuilder {

        private int bossGroupThreadCount = 1;
        private int workerGroupThreadCount = 4;
        private LinkedHashMap<String, CloneableHandler> additionalTcpHandlers = new LinkedHashMap<>();

        public ClientBuilder addAdditionalTcpHandler(String name, CloneableHandler handler) {
            this.additionalTcpHandlers.put(name, handler);
            return this;
        }

        public ClientBuilder addCallbackHandler() {
            this.additionalTcpHandlers.put("callbackHandler", new CallbackHandler());
            return this;
        }

        public ClientBuilder addEventHandler(boolean enableReceivingThread) {
            this.additionalTcpHandlers.put("eventHandler", new EventHandler(enableReceivingThread));
            return this;
        }
    }
}
