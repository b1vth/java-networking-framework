package pl.wfa.server.handler.tcp;

import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import lombok.RequiredArgsConstructor;
import pl.wfa.common.netty.handler.HandlerPriority;
import pl.wfa.server.client.ClientHolder;

import java.util.UUID;

@RequiredArgsConstructor
public class DefaultErrorHandler extends ChannelDuplexHandler implements HandlerPriority {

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
    }

    @Override
    public int getPriority() {
        return Integer.MAX_VALUE;
    }
}
