package pl.wfa.server;

import io.micrometer.core.instrument.Clock;
import io.micrometer.core.instrument.binder.jvm.ClassLoaderMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmGcMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmMemoryMetrics;
import io.micrometer.core.instrument.binder.jvm.JvmThreadMetrics;
import io.micrometer.core.instrument.binder.system.ProcessorMetrics;
import io.micrometer.prometheus.PrometheusConfig;
import io.micrometer.prometheus.PrometheusMeterRegistry;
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
import io.netty.util.ResourceLeakDetector;
import io.prometheus.client.CollectorRegistry;
import io.prometheus.client.hotspot.DefaultExports;
import lombok.Builder;
import lombok.Getter;
import pl.wfa.common.encryption.CryptManager;
import pl.wfa.common.logger.LogManager;
import pl.wfa.common.netty.handler.CloneableHandler;
import pl.wfa.common.netty.handler.callback.CallbackHandler;
import pl.wfa.common.netty.handler.encoder.PacketDecoder;
import pl.wfa.common.netty.handler.encoder.PacketEncoder;
import pl.wfa.common.netty.handler.encoder.PacketLengthHandler;
import pl.wfa.common.netty.handler.event.EventHandler;
import pl.wfa.common.packet.Packet;
import pl.wfa.server.client.ClientHolder;
import pl.wfa.server.event.ServerInitializedEvent;
import pl.wfa.server.event.ServerPreInitializeEvent;
import pl.wfa.server.handler.tcp.*;
import pl.wfa.server.listener.EncryptionResponsePacketListener;
import pl.wfa.server.listener.PostClientVerificationEncryptionListener;
import pl.wfa.server.handler.ProtocolDetectionHandler;
import pl.wfa.server.handler.http.PrometheusHandler;
import org.greenrobot.eventbus.EventBus;

import java.io.IOException;
import java.security.KeyPair;
import java.util.*;
import java.util.stream.Collectors;

public class Server implements IServer {

    @Getter
    private static final String SERVER_VERSION = getVersion();

    private final String ip;
    private final short port;
    private final int bossGroupThreadCount;
    private final int workerGroupThreadCount;
    private final boolean useLeakDetector;
    private ChannelFuture future;
    private EventLoopGroup bossGroup;
    private EventLoopGroup workerGroup;

    @Getter
    private final LinkedHashMap<String, CloneableHandler> additionalTcpHandlers;

    @Getter
    private final LinkedHashMap<String, CloneableHandler> additionalHttpHandlers;

    @Getter
    private final PrometheusMeterRegistry prometheusRegistry;

    @Getter
    private final ClientHolder clientHolder;

    private final boolean defaultErrorHandlerEnabled;

    @Builder
    public Server(String ip, short port, int bossGroupThreadCount, int workerGroupThreadCount, boolean useLeakDetector, LinkedHashMap<String, CloneableHandler> additionalTcpHandlers, LinkedHashMap<String, CloneableHandler> additionalHttpHandlers, ClientHolder clientHolder, boolean encryptionEnabled, boolean prometheusEnabled, boolean defaultErrorHandlerEnabled) {
        this.ip = ip;
        this.port = port;
        this.bossGroupThreadCount = bossGroupThreadCount;
        this.workerGroupThreadCount = workerGroupThreadCount;
        this.useLeakDetector = useLeakDetector;
        this.additionalTcpHandlers = additionalTcpHandlers;
        this.additionalHttpHandlers = additionalHttpHandlers;
        this.clientHolder = clientHolder;
        this.defaultErrorHandlerEnabled = defaultErrorHandlerEnabled;


        if(!useLeakDetector) {
            ResourceLeakDetector.setLevel(ResourceLeakDetector.Level.DISABLED);
        }

        if (prometheusEnabled) {
            prometheusRegistry = new PrometheusMeterRegistry(PrometheusConfig.DEFAULT, CollectorRegistry.defaultRegistry, Clock.SYSTEM);
            initPrometheusMetrics();
            this.additionalHttpHandlers.put("prometheusHandler", new PrometheusHandler(prometheusRegistry));
        } else prometheusRegistry = null;

        if (encryptionEnabled) {
            final KeyPair serverKeyPair = CryptManager.generateKeyPair();
            EventBus.getDefault().register(new PostClientVerificationEncryptionListener(serverKeyPair));
            EventBus.getDefault().register(new EncryptionResponsePacketListener(serverKeyPair, clientHolder));
            if (additionalTcpHandlers.containsKey("clientVerification")) {
                additionalTcpHandlers.remove("clientVerification");
                additionalTcpHandlers.put("clientVerification", new ClientVerificationHandler(true, 10, clientHolder));
            }

            if (additionalTcpHandlers.containsKey("clientCreation")) {
                additionalTcpHandlers.remove("clientCreation");
                additionalTcpHandlers.put("clientCreation", new ClientCreationHandler(clientHolder, true, this.additionalTcpHandlers.containsKey("clientVerification")));
            }
        }

        if(defaultErrorHandlerEnabled) {
            additionalTcpHandlers.put("default-error-handler", new DefaultErrorHandler(this.clientHolder));
        }
    }

    @Override
    public void start() {

        final ServerPreInitializeEvent serverPreInitializeEvent = new ServerPreInitializeEvent(this.ip, this.port, new HashMap<>());

        if (EventBus.getDefault().hasSubscriberForEvent(ServerPreInitializeEvent.class))
            EventBus.getDefault().post(serverPreInitializeEvent);

        this.bossGroup = Epoll.isAvailable() ? new EpollEventLoopGroup(bossGroupThreadCount) : new NioEventLoopGroup(bossGroupThreadCount);
        this.workerGroup = Epoll.isAvailable() ? new EpollEventLoopGroup(workerGroupThreadCount) : new NioEventLoopGroup(workerGroupThreadCount);


        try {
            LogManager.getLogger().info("Initializing netty socket channel");
            final ServerBootstrap serverBootstrap = new ServerBootstrap();
            serverBootstrap
                    .group(bossGroup, workerGroup)
                    .channel(Epoll.isAvailable() ? EpollServerSocketChannel.class : NioServerSocketChannel.class)
                    .childHandler(new ChannelInitializer<>() {
                        @Override
                        protected void initChannel(Channel channel) throws Exception {
                            if (!serverPreInitializeEvent.getAdditionalChannelOptionsMap().isEmpty())
                                channel.config().setOptions(serverPreInitializeEvent.getAdditionalChannelOptionsMap());
                            channel.config().setOption(ChannelOption.IP_TOS, 0x18);
                            channel.config().setAllocator(PooledByteBufAllocator.DEFAULT);
                            final LinkedHashMap<String, ChannelHandler> sortedHttpHandlers = prepareHttpHandlers();
                            final LinkedHashMap<String, ChannelHandler> sortedTcpHandlers = prepareTcpHandlers();
                            channel.pipeline().addLast("protocolVerification", new ProtocolDetectionHandler(clientHolder, defaultErrorHandlerEnabled, sortedTcpHandlers, sortedHttpHandlers));
                        }
                    })
                    .childOption(ChannelOption.TCP_NODELAY, true)
                    .childOption(ChannelOption.SO_KEEPALIVE, true)
                    .childOption(ChannelOption.ALLOCATOR, PooledByteBufAllocator.DEFAULT);

            this.future = serverBootstrap.bind(serverPreInitializeEvent.getIp(), serverPreInitializeEvent.getPort()).syncUninterruptibly();
            if (future.isSuccess()) {

                if (EventBus.getDefault().hasSubscriberForEvent(ServerInitializedEvent.class))
                    EventBus.getDefault().post(new ServerInitializedEvent(this));

                LogManager.getLogger().info("Server started on " + serverPreInitializeEvent.getIp() + ":" + serverPreInitializeEvent.getPort());

            } else {
                LogManager.getLogger().error(future.cause().getMessage());
                System.exit(1);
            }

        } catch (Exception e) {
            LogManager.getLogger().error("Encountered exception when initializing netty socket channel: {%s}".formatted(e.getMessage()));
            System.exit(1);
        }
    }

    private LinkedHashMap<String, ChannelHandler> prepareTcpHandlers() {
        final LinkedHashMap<String, ChannelHandler> sortedTcpHandlers = sortHandlers(additionalTcpHandlers);
        final LinkedHashMap<String, ChannelHandler> newTcpMap = new LinkedHashMap<>();

        newTcpMap.put("packetLengthHandler", new PacketLengthHandler());
        newTcpMap.put("packetDecoder", new PacketDecoder());
        newTcpMap.put("packetEncoder", new PacketEncoder());
        newTcpMap.put("disconnectHandler", new ClientDisconnectHandler(clientHolder));

        newTcpMap.putAll(sortedTcpHandlers);

        newTcpMap.put("defaultSimpleChannelInboundHandler", new DefaultSimpleChannelInboundHandler());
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
        if (clientHolder != null) {
            clientHolder.getData().values().forEach(connection -> connection.sendPacket(packet));
        }
    }

    private void initPrometheusMetrics() {
        DefaultExports.initialize();
        new ProcessorMetrics().bindTo(prometheusRegistry);
        new ClassLoaderMetrics().bindTo(prometheusRegistry);
        new JvmMemoryMetrics().bindTo(prometheusRegistry);
        new JvmGcMetrics().bindTo(prometheusRegistry);
        new ProcessorMetrics().bindTo(prometheusRegistry);
        new JvmThreadMetrics().bindTo(prometheusRegistry);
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

        private int bossGroupThreadCount = 1;
        private int workerGroupThreadCount = 4;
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

        public ServerBuilder addClientVerificationHandler(int timeoutSeconds) {
            this.additionalTcpHandlers.put("clientVerification", new ClientVerificationHandler(encryptionEnabled, timeoutSeconds, clientHolder));
            return this;
        }

        public ServerBuilder addClientVerificationHandler() {
            this.additionalTcpHandlers.put("clientVerification", new ClientVerificationHandler(encryptionEnabled, 10, clientHolder));
            return this;
        }

        public ServerBuilder addCallbackHandler() {
            this.additionalTcpHandlers.put("callbackHandler", new CallbackHandler());
            return this;
        }

        public ServerBuilder addClientCreationHandler() {
            this.additionalTcpHandlers.put("clientCreation", new ClientCreationHandler(clientHolder, encryptionEnabled, this.additionalTcpHandlers.containsKey("clientVerification")));
            return this;
        }

        public ServerBuilder addEventHandler(boolean enableReceivingThread) {
            this.additionalTcpHandlers.put("eventHandler", new EventHandler(enableReceivingThread));
            return this;
        }
    }
}
