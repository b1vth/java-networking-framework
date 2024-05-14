package pl.wfa.server.handler.tcp;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import pl.wfa.common.packet.Packet;

public class DefaultSimpleChannelInboundHandler extends SimpleChannelInboundHandler<Packet> {

    public DefaultSimpleChannelInboundHandler() {
        super(false);
    }

    @Override
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, Packet packet) throws Exception {
    }
}
