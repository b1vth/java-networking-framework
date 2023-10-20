package me.bifu.server;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.epoll.Epoll;
import io.netty.channel.epoll.EpollEventLoopGroup;
import io.netty.channel.epoll.EpollServerSocketChannel;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import me.bifu.common.logger.LogManager;
import lombok.Builder;
import me.bifu.common.packet.Packet;

public class Server implements IServer {

    private final String ip;
    private final short port;
    private final int bossGroupThreadCount;
    private final int workerGroupThreadCount;

    private ChannelFuture future;
    private EventLoopGroup bossGroup;
    private EventLoopGroup workerGroup;

    @Builder
    public Server(String ip, short port, int bossGroupThreadCount, int workerGroupThreadCount) {
        this.ip = ip;
        this.port = port;
        this.bossGroupThreadCount = bossGroupThreadCount;
        this.workerGroupThreadCount = workerGroupThreadCount;
    }

    @Override
    public void start() {
        this.bossGroup = Epoll.isAvailable() ? new EpollEventLoopGroup(1) : new NioEventLoopGroup(1);
        this.workerGroup = Epoll.isAvailable() ? new EpollEventLoopGroup(4) : new NioEventLoopGroup(4);

        try {
            LogManager.getLogger().info("Initializing netty socket channel");
            final ServerBootstrap serverBootstrap = new ServerBootstrap();

            // new DefaultChannelInitializer(new ServerHandler(clientManager, userRepository, userManager))
            serverBootstrap
                    .group(bossGroup, workerGroup)
                    .channel(Epoll.isAvailable() ? EpollServerSocketChannel.class : NioServerSocketChannel.class)
                    .childHandler(new ChannelInitializer<>() {
                        @Override
                        protected void initChannel(Channel channel) throws Exception {
                            // TODO: Create default channel initializer,
                            //      add protocol verification,
                            //      client verification,
                            //      packet encoders,
                            //      packet decoders,
                            //      callback handlers,
                            //      event handlers,
                            //      error handlers,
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
            e.printStackTrace();
        }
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
}
