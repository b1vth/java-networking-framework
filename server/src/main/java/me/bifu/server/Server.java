package me.bifu.server;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.buffer.PooledByteBufAllocator;
import io.netty.channel.*;
import io.netty.channel.epoll.Epoll;
import io.netty.channel.epoll.EpollEventLoopGroup;
import io.netty.channel.epoll.EpollServerSocketChannel;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import lombok.Builder;
import lombok.Getter;
import me.bifu.common.encryption.CryptManager;
import me.bifu.common.logger.LogManager;
import me.bifu.common.netty.handler.CloneableHandler;
import me.bifu.common.netty.handler.callback.CallbackHandler;
import me.bifu.common.netty.handler.encoder.PacketDecoder;
import me.bifu.common.netty.handler.encoder.PacketEncoder;
import me.bifu.common.netty.handler.encoder.PacketLengthHandler;
import me.bifu.common.netty.handler.event.EventHandler;
import me.bifu.common.packet.Packet;
import me.bifu.server.client.ClientHolder;
import me.bifu.server.listener.EncryptionResponsePacketListener;
import me.bifu.server.listener.PostClientVerificationEncryptionListener;
import me.bifu.server.netty.handler.ProtocolDetectionHandler;
import me.bifu.server.netty.handler.tcp.ClientCreationHandler;
import me.bifu.server.netty.handler.tcp.ClientVerificationHandler;
import org.greenrobot.eventbus.EventBus;

import java.io.IOException;
import java.security.KeyPair;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.stream.Collectors;

public class Server implements IServer {

    @Getter
    private static final String SERVER_VERSION = getVersion();

    private final String ip;
    private final short port;
    private final int bossGroupThreadCount;
    private final int workerGroupThreadCount;
    private ChannelFuture future;
    private EventLoopGroup bossGroup;
    private EventLoopGroup workerGroup;

    private final LinkedHashMap<String, CloneableHandler> additionalTcpHandlers;
    private final LinkedHashMap<String, CloneableHandler> additionalHttpHandlers;

    @Getter
    private final ClientHolder clientHolder;

    @Builder
    public Server(String ip, short port, int bossGroupThreadCount, int workerGroupThreadCount, LinkedHashMap<String, CloneableHandler> additionalTcpHandlers, LinkedHashMap<String, CloneableHandler> additionalHttpHandlers, ClientHolder clientHolder, boolean encryptionEnabled) {
        this.ip = ip;
        this.port = port;
        this.bossGroupThreadCount = bossGroupThreadCount;
        this.workerGroupThreadCount = workerGroupThreadCount;
        this.additionalTcpHandlers = additionalTcpHandlers;
        this.additionalHttpHandlers = additionalHttpHandlers;
        this.clientHolder = clientHolder;

        if(encryptionEnabled) {
            final KeyPair serverKeyPair = CryptManager.generateKeyPair();
            EventBus.getDefault().register(new PostClientVerificationEncryptionListener(serverKeyPair));
            EventBus.getDefault().register(new EncryptionResponsePacketListener(serverKeyPair, clientHolder));
            if(additionalTcpHandlers.containsKey("clientVerification")) {
                additionalTcpHandlers.remove("clientVerification");
                additionalTcpHandlers.put("clientVerification", new ClientVerificationHandler(true, 10, clientHolder));
            }
        }
    }

    @Override
    public void start() {
        this.bossGroup = Epoll.isAvailable() ? new EpollEventLoopGroup(bossGroupThreadCount) : new NioEventLoopGroup(bossGroupThreadCount);
        this.workerGroup = Epoll.isAvailable() ? new EpollEventLoopGroup(workerGroupThreadCount) : new NioEventLoopGroup(workerGroupThreadCount);

        final LinkedHashMap<String, ChannelHandler> sortedTcpHandlers = prepareTcpHandlers();
        final LinkedHashMap<String, ChannelHandler> sortedHttpHandlers = prepareHttpHandlers();

        try {
            LogManager.getLogger().info("Initializing netty socket channel");
            final ServerBootstrap serverBootstrap = new ServerBootstrap();
            serverBootstrap
                    .group(bossGroup, workerGroup)
                    .channel(Epoll.isAvailable() ? EpollServerSocketChannel.class : NioServerSocketChannel.class)
                    .childHandler(new ChannelInitializer<>() {
                        @Override
                        protected void initChannel(Channel channel) throws Exception {
                            channel.config().setOption(ChannelOption.IP_TOS, 0x18);
                            channel.config().setAllocator(PooledByteBufAllocator.DEFAULT);

                            channel.pipeline().addLast("protocolVerification", new ProtocolDetectionHandler(sortedTcpHandlers, sortedHttpHandlers));

                            // TODO: Create default channel initializer,
                            //      add protocol verification, DONE
                            //      client verification, DONE
                            //      packet encoders, DONE
                            //      packet decoders, DONE
                            //      callback handlers, // DONE
                            //      event handlers, // DONE
                            //      error handlers, // DONE
                            //      encryption handlers // DONE first server sends encryption request with public rsa key, then client sends new AES as well as own public key encrypted, server starts to encrypt data using AES sent by client
                            //      possibly prometheus statistics handler
                            //      and more
                        }
                    })
                    .childOption(ChannelOption.TCP_NODELAY, true)
                    .childOption(ChannelOption.SO_KEEPALIVE, true);

            this.future = serverBootstrap.bind(ip, port).syncUninterruptibly();
            if (future.isSuccess()) LogManager.getLogger().info("Server started on " + ip + ":" + port);
            else LogManager.getLogger().error(future.cause().getMessage());
        } catch (Exception e) {
            LogManager.getLogger().error("Encountered exception when initializing netty socket channel: {%s}".formatted(e.getMessage()));
        }
    }

    private LinkedHashMap<String, ChannelHandler> prepareTcpHandlers() {
        final LinkedHashMap<String, ChannelHandler> sortedTcpHandlers = sortHandlers(additionalTcpHandlers);
        final LinkedHashMap<String, ChannelHandler> newTcpMap = new LinkedHashMap<>();

        newTcpMap.put("packetLengthHandler", new PacketLengthHandler());
        newTcpMap.put("packetDecoder", new PacketDecoder());
        newTcpMap.put("packetEncoder", new PacketEncoder());

        newTcpMap.putAll(sortedTcpHandlers);
        return newTcpMap;
    }

    private LinkedHashMap<String, ChannelHandler> prepareHttpHandlers() {
        final LinkedHashMap<String, ChannelHandler> sortedHttpHandlers = sortHandlers(additionalHttpHandlers);
        final LinkedHashMap<String, ChannelHandler> newHttpMap = new LinkedHashMap<>();

        newHttpMap.put("httpServerCodec", new HttpServerCodec());
        newHttpMap.put("httpObjectAggregator", new HttpObjectAggregator(65536));
        newHttpMap.putAll(sortedHttpHandlers);
        return newHttpMap;
    }

    @Override
    public void stop() throws InterruptedException {
        bossGroup.shutdownGracefully().sync();
        workerGroup.shutdownGracefully().sync();
        future.channel().closeFuture().sync();
    }

    @Override
    public void broadcastPacket(Packet packet) {
        // TODO: Client manager and a way to broadcast packet to all clients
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

    private static String getVersion() {
        final Properties properties = new Properties();
        try {
            properties.load(Server.class.getClassLoader().getResourceAsStream("project.properties"));
        } catch (IOException e) {
            LogManager.getLogger().error("Could not find project.properties file!");
            throw new RuntimeException(e);
        }
        return properties.getProperty("version");
    }

    public static class ServerBuilder {
        private LinkedHashMap<String, CloneableHandler> additionalTcpHandlers = new LinkedHashMap<>();
        private LinkedHashMap<String, CloneableHandler> additionalHttpHandlers = new LinkedHashMap<>();

        private ClientHolder clientHolder = new ClientHolder();

        public ServerBuilder addAdditionalTcpHandler(String name, CloneableHandler handler) {
            this.additionalTcpHandlers.put(name, handler);
            return this;
        }

        public ServerBuilder addAdditionalHttpHandler(String name, CloneableHandler handler) {
            this.additionalHttpHandlers.put(name, handler);
            return this;
        }

        public ServerBuilder addClientVerificationHandler() {
            this.additionalTcpHandlers.put("clientVerification", new ClientVerificationHandler(encryptionEnabled,10, clientHolder));
            return this;
        }

        public ServerBuilder addCallbackHandler() {
            this.additionalTcpHandlers.put("callbackHandler", new CallbackHandler());
            return this;
        }

        public ServerBuilder addClientCreationHandler() {
            this.additionalTcpHandlers.put("clientCreation", new ClientCreationHandler(clientHolder));
            return this;
        }

        public ServerBuilder addEventHandler(boolean enableReceivingThread) {
            this.additionalTcpHandlers.put("eventHandler", new EventHandler(enableReceivingThread));
            return this;
        }
    }
}
