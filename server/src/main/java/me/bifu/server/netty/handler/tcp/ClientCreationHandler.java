package me.bifu.server.netty.handler.tcp;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.util.AttributeKey;
import lombok.RequiredArgsConstructor;
import me.bifu.common.logger.LogManager;
import me.bifu.common.netty.handler.CloneableHandler;
import me.bifu.common.packet.Packet;
import me.bifu.server.client.ClientHolder;
import me.bifu.server.client.ConnectedClient;

import java.util.UUID;

@RequiredArgsConstructor
public class ClientCreationHandler extends ChannelInboundHandlerAdapter implements CloneableHandler {

    private static final AttributeKey<UUID> CLIENT_UUID_ATTRIBUTE = AttributeKey.valueOf("clientUniqueId");

    private final ClientHolder clientHolder;

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {

        if (msg instanceof Packet packet) {
            clientHolder.addData(packet.getClientUniqueId(), new ConnectedClient(packet.getClientUniqueId(), ctx.channel()));
            LogManager.getLogger().info("Created client with UUID {%s}".formatted(packet.getClientUniqueId().toString()));

            super.channelRead(ctx, msg);

            ctx.pipeline().addAfter("clientCreation", "defaultErrorHandler", new DefaultErrorHandler(packet.getClientUniqueId(), clientHolder));
            ctx.pipeline().remove(this);
            ctx.attr(CLIENT_UUID_ATTRIBUTE).setIfAbsent(packet.getClientUniqueId());
        }
    }

    @Override
    public CloneableHandler copy() {
        return new ClientCreationHandler(clientHolder);
    }

    @Override
    public int getPriority() {
        return 1;
    }
}
