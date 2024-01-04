package me.bifu.server.netty.handler.tcp;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import lombok.RequiredArgsConstructor;
import me.bifu.common.netty.handler.HandlerPriority;
import me.bifu.server.client.ClientHolder;

import java.util.UUID;

@RequiredArgsConstructor
public class DefaultErrorHandler extends ChannelInboundHandlerAdapter implements HandlerPriority {

    private final UUID currentChannelClientUniqueId;
    private final ClientHolder clientHolder;

    @Override
    public void channelUnregistered(ChannelHandlerContext ctx) throws Exception {
        clientHolder.removeData(currentChannelClientUniqueId);
        super.channelUnregistered(ctx);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        clientHolder.removeData(currentChannelClientUniqueId);
        super.channelInactive(ctx);
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        clientHolder.removeData(currentChannelClientUniqueId);
        cause.printStackTrace();
        //super.exceptionCaught(ctx, cause);
    }

    @Override
    public int getPriority() {
        return Integer.MAX_VALUE;
    }
}
