package me.bifu.server.netty.handler.tcp;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.util.concurrent.ScheduledFuture;
import lombok.RequiredArgsConstructor;
import me.bifu.common.netty.handler.CloneableHandler;

import java.util.concurrent.TimeUnit;

@RequiredArgsConstructor
public class ClientVerificationHandler extends ChannelInboundHandlerAdapter implements CloneableHandler {

    private ScheduledFuture<?> timeoutFuture;

    private final int timeoutSeconds;

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        startTimeoutTimer(ctx);
        super.channelActive(ctx);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        cancelTimeoutTimer();
        super.channelInactive(ctx);
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        /*if (msg instanceof ClientVerificationResponsePacket responsePacket) {
            if (responsePacket.getResult() == 123L) {
                cancelTimeoutTimer();
                LogManager.getLogger().info("Client verified successfully");
                ctx.channel().pipeline().remove(this);
                ctx.channel().pipeline().addLast(new DefaultHandler());
                connectedClientsManager.addData(responsePacket.getSendingServerUUID(), ctx.channel());
                ctx.pipeline().addLast(new ExceptionHandler(responsePacket.getSendingServerUUID(), connectedClientsManager));
            } else {
                LogManager.getLogger().warn("Client sent wrong verification code!");
                ctx.close();
            }
        }
        super.channelRead(ctx, msg);*/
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
        return new ClientVerificationHandler(timeoutSeconds);
    }

    @Override
    public int getPriority() {
        return 1;
    }
}
