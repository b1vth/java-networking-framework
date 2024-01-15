package me.bifu.server.netty.handler.tcp;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import lombok.RequiredArgsConstructor;
import me.bifu.common.connection.Connection;
import me.bifu.common.logger.LogManager;
import me.bifu.common.netty.handler.CloneableHandler;
import me.bifu.common.packet.Packet;
import me.bifu.common.packet.impl.ConnectionStateChangePacket;
import me.bifu.server.client.ClientHolder;
import me.bifu.server.client.ConnectedClient;
import me.bifu.server.event.PostClientCreationEvent;
import me.bifu.server.event.PostClientVerificationEvent;
import org.greenrobot.eventbus.EventBus;

@RequiredArgsConstructor
public class ClientCreationHandler extends ChannelInboundHandlerAdapter implements CloneableHandler {

    private final ClientHolder clientHolder;
    private final boolean shouldEncrypt;
    private final boolean verificationEnabled;

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {

        if (msg instanceof Packet packet) {
            final ConnectedClient client = new ConnectedClient(packet.getClientUniqueId(), ctx.channel());
            clientHolder.addData(packet.getClientUniqueId(), client);
            LogManager.getLogger().info("Created client with UUID {%s}".formatted(packet.getClientUniqueId().toString()));
            if(EventBus.getDefault().hasSubscriberForEvent(PostClientCreationEvent.class)) EventBus.getDefault().post(new PostClientCreationEvent(client));
            if(shouldEncrypt && !verificationEnabled && EventBus.getDefault().hasSubscriberForEvent(PostClientVerificationEvent.class)) EventBus.getDefault().post(new PostClientVerificationEvent(client, ctx.channel()));

            if(!shouldEncrypt)
                ctx.writeAndFlush(new ConnectionStateChangePacket(Connection.ConnectionState.AUTHENTICATED));

            super.channelRead(ctx, msg);

            ctx.pipeline().addAfter("clientCreation", "defaultErrorHandler", new DefaultErrorHandler(packet.getClientUniqueId(), clientHolder));
            ctx.pipeline().remove(this);
        }
    }

    @Override
    public CloneableHandler copy() {
        return new ClientCreationHandler(clientHolder, shouldEncrypt, verificationEnabled);
    }

    @Override
    public int getPriority() {
        return 1;
    }
}
