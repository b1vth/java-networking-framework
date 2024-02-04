package pl.wfa.server.handler.tcp;

import io.netty.channel.*;
import io.netty.util.concurrent.ScheduledFuture;
import lombok.RequiredArgsConstructor;
import pl.wfa.common.connection.Connection;
import pl.wfa.common.logger.LogManager;
import pl.wfa.common.netty.handler.CloneableHandler;
import pl.wfa.common.packet.Packet;
import pl.wfa.common.packet.impl.ClientVerificationResponsePacket;
import pl.wfa.common.packet.impl.ConnectionStateChangePacket;
import pl.wfa.common.packet.impl.DisconnectPacket;
import pl.wfa.common.packet.impl.PrepareTCPChannelPacket;
import pl.wfa.server.Server;
import pl.wfa.server.client.ClientHolder;
import pl.wfa.server.event.PostClientVerificationEvent;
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
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        cancelTimeoutTimer();
        super.channelInactive(ctx);
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if (msg instanceof PrepareTCPChannelPacket) return;
        if (msg instanceof ClientVerificationResponsePacket responsePacket) {
            if (validateVersion(responsePacket)) {
                cancelTimeoutTimer();
                LogManager.getLogger().debug("Client {} verified successfully", responsePacket.getClientUniqueId());
                clientHolder.getData(responsePacket.getClientUniqueId()).ifPresentOrElse(connection -> {
                    if (!shouldEncrypt)
                        connection.setConnectionState(Connection.ConnectionState.AUTHENTICATED);
                    if (EventBus.getDefault().hasSubscriberForEvent(PostClientVerificationEvent.class))
                        EventBus.getDefault().post(new PostClientVerificationEvent(connection, ctx.channel()));
                }, () -> {
                    if (EventBus.getDefault().hasSubscriberForEvent(PostClientVerificationEvent.class))
                        EventBus.getDefault().post(new PostClientVerificationEvent(null, ctx.channel()));
                });
                ctx.channel().pipeline().remove(this);
                return;
            } else {
                LogManager.getLogger().warn("Client sent wrong verification code!");
                sendDisconnectPacket(ctx, DisconnectPacket.Reason.WRONG_VERIFICATION_CODE);
            }
        }

        if (msg instanceof Packet) {
            sendDisconnectPacket(ctx, DisconnectPacket.Reason.WRONG_PACKET);
            return;
        }
        super.channelRead(ctx, msg);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        cancelTimeoutTimer();
        sendDisconnectPacket(ctx, DisconnectPacket.Reason.EXCEPTION);
    }

    private boolean validateVersion(ClientVerificationResponsePacket responsePacket) {
        return responsePacket.getResponse() == Server.getSERVER_VERSION().hashCode();
    }

    private void startTimeoutTimer(ChannelHandlerContext ctx) {
        timeoutFuture = ctx.executor().schedule(() -> {
            sendDisconnectPacket(ctx, DisconnectPacket.Reason.AUTHENTICATION_TIMEOUT);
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
        return 5;
    }

    private void sendDisconnectPacket(ChannelHandlerContext ctx, DisconnectPacket.Reason reason) {
        ctx.writeAndFlush(new DisconnectPacket(reason)).addListener((ChannelFutureListener) channelFuture -> channelFuture.channel().close());
    }
}
