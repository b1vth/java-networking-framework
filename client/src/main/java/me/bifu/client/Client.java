package me.bifu.client;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.*;
import io.netty.channel.epoll.Epoll;
import io.netty.channel.epoll.EpollEventLoopGroup;
import io.netty.channel.epoll.EpollSocketChannel;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.util.concurrent.DefaultThreadFactory;
import lombok.Builder;
import me.bifu.common.logger.LogManager;
import me.bifu.common.netty.handler.CloneableHandler;
import me.bifu.common.packet.Packet;

import java.util.LinkedHashMap;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ThreadFactory;

public class Client implements IClient {

    private final String ip;
    private final int port;
    private final UUID clientUniqueID;
    private final int workerGroupThreadCount;
    private Channel channel;

    private EventLoopGroup bossGroup;
    private EventLoopGroup workerGroup;

    private final LinkedHashMap<String, CloneableHandler> additionalTcpHandlers;

    @Builder
    public Client(String ip, int port, int workerGroupThreadCount, LinkedHashMap<String, CloneableHandler> additionalTcpHandlers, LinkedHashMap<String, CloneableHandler> additionalHttpHandlers) {
        this.clientUniqueID = UUID.randomUUID();
        this.ip = ip;
        this.port = port;
        this.workerGroupThreadCount = workerGroupThreadCount;
        this.additionalTcpHandlers = additionalTcpHandlers;
    }

    @Override
    public CompletableFuture<Boolean> connect() {
        final boolean epoolAvailable = Epoll.isAvailable();

        final CompletableFuture<Boolean> clientCompletableFuture = new CompletableFuture<>();

        ThreadFactory workerFactory = new DefaultThreadFactory("hermes-worker", true);

        final EventLoopGroup workerGroup = epoolAvailable ? new EpollEventLoopGroup((workerGroupThreadCount), workerFactory) : new NioEventLoopGroup(workerGroupThreadCount, workerFactory);

        final ChannelFuture future = new Bootstrap().channel(epoolAvailable ? EpollSocketChannel.class : NioSocketChannel.class)
                .group(workerGroup)
                .handler(new ChannelInitializer<>() {
                    @Override
                    protected void initChannel(Channel channel) throws Exception {

                    }
                }).option(ChannelOption.SO_KEEPALIVE, true)
                .connect(ip, port).syncUninterruptibly();

        if (future.isSuccess()) {
            LogManager.getLogger().info("Connected to " + future.channel().remoteAddress());
            channel = future.channel();
            clientCompletableFuture.complete(true);
        } else {
            LogManager.getLogger().error("Encountered exception when connecting to server: {%s}".formatted(future.cause().getMessage()));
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

    @Override
    public UUID getUniqueId() {
        return clientUniqueID;
    }

    @Override
    public void sendPacket(Packet packet) {
        this.channel.writeAndFlush(packet);
    }

    @Override
    public void close() throws InterruptedException, ExecutionException {
        disconnect().get();
    }
}
