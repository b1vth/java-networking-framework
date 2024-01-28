package pl.wfa.client.handler;

import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import lombok.RequiredArgsConstructor;
import pl.wfa.common.netty.handler.CloneableHandler;

public class DefaultErrorHandler extends ChannelDuplexHandler implements CloneableHandler {

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        cause.printStackTrace();
    }

    @Override
    public int getPriority() {
        return Integer.MAX_VALUE;
    }


    @Override
    public CloneableHandler copy() {
        return new DefaultErrorHandler();
    }
}
