package me.bifu.common.netty.handler.callback;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import me.bifu.common.callback.ClientAdapter;
import me.bifu.common.netty.handler.CloneableHandler;
import me.bifu.common.packet.Packet;

public class CallbackHandler extends ChannelInboundHandlerAdapter implements CloneableHandler {

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if(msg instanceof Packet) {
            Packet packet = (Packet) msg;
            ClientAdapter.getCallbackCatcher().complete(packet);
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
