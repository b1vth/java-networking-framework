package pl.wfa.common.netty.handler.callback;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import pl.wfa.common.callback.ClientAdapter;
import pl.wfa.common.netty.handler.CloneableHandler;
import pl.wfa.common.packet.Packet;
import pl.wfa.common.packet.impl.TestPacket;

public class CallbackHandler extends ChannelInboundHandlerAdapter implements CloneableHandler {

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if(msg instanceof Packet) {
            Packet packet = (Packet) msg;
            if(ClientAdapter.getCallbackCatcher().complete(packet)) packet.setHandled(true);
            super.channelRead(ctx, msg);
        }
    }

    @Override
    public CloneableHandler copy() {
        return new CallbackHandler();
    }

    @Override
    public int getPriority() {
        return 3;
    }
}
