package me.bifu.server.netty.handler.tcp;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.util.concurrent.ScheduledFuture;
import lombok.RequiredArgsConstructor;
import me.bifu.common.connection.Connection;
import me.bifu.common.logger.LogManager;
import me.bifu.common.netty.handler.CloneableHandler;
import me.bifu.common.packet.Packet;
import me.bifu.common.packet.impl.ClientVerificationResponsePacket;
import me.bifu.common.packet.impl.ConnectionStateChangePacket;
import me.bifu.server.Server;
import me.bifu.server.client.ClientHolder;
import me.bifu.server.event.PostClientVerificationEvent;
import org.greenrobot.eventbus.EventBus;

import java.util.concurrent.TimeUnit;

@RequiredArgsConstructor
public class ClientVerificationHandler extends ChannelInboundHandlerAdapter implements CloneableHandler {

    private ScheduledFuture<?> timeoutFuture;

    private final boolean shouldEncrypt;
    private final int timeoutSeconds;
    private final ClientHolder clientHolder;

    @Override
    public void handlerAdded(ChannelHandlerContext ctx) throws Exception {
        startTimeoutTimer(ctx);
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        super.channelActive(ctx);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        cancelTimeoutTimer();
        super.channelInactive(ctx);
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if (msg instanceof ClientVerificationResponsePacket responsePacket) {
            if (validateVersion(responsePacket)) {
                cancelTimeoutTimer();
                LogManager.getLogger().info("Client verified successfully");
                clientHolder.getData(responsePacket.getClientUniqueId()).ifPresentOrElse(connection -> {
                    if (!shouldEncrypt)
                        connection.setConnectionState(Connection.ConnectionState.AUTHENTICATED);
                    if (EventBus.getDefault().hasSubscriberForEvent(PostClientVerificationEvent.class))
                        EventBus.getDefault().post(new PostClientVerificationEvent(connection, ctx.channel()));
                }, () -> {
                    if (EventBus.getDefault().hasSubscriberForEvent(PostClientVerificationEvent.class))
                        EventBus.getDefault().post(new PostClientVerificationEvent(null, ctx.channel()));
                });

                if (!shouldEncrypt)
                    ctx.writeAndFlush(new ConnectionStateChangePacket(Connection.ConnectionState.AUTHENTICATED));


                ctx.channel().pipeline().remove(this);
                return;
            } else {
                LogManager.getLogger().warn("Client sent wrong verification code!");
                ctx.close();
            }
        }

        if (msg instanceof Packet) {
            ctx.close();
            return;
        }
        super.channelRead(ctx, msg);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        cancelTimeoutTimer();
        ctx.close();
    }

    private boolean validateVersion(ClientVerificationResponsePacket responsePacket) {
        return responsePacket.getResponse() == Server.getSERVER_VERSION().hashCode();
    }

    private void startTimeoutTimer(ChannelHandlerContext ctx) {
        timeoutFuture = ctx.executor().schedule(() -> {
            ctx.close();
        }, timeoutSeconds, TimeUnit.SECONDS);
    }

    private void cancelTimeoutTimer() {
        if (timeoutFuture != null && !timeoutFuture.isCancelled())
            timeoutFuture.cancel(false);
    }

    @Override
    public CloneableHandler copy() {
        return new ClientVerificationHandler(shouldEncrypt, timeoutSeconds, clientHolder);
    }

    @Override
    public int getPriority() {
        return 2;
    }
}
