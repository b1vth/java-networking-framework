package pl.wfa.common.netty.handler.encoder;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageEncoder;
import pl.wfa.common.netty.handler.CloneableHandler;
import pl.wfa.common.packet.Packet;
import pl.wfa.common.packet.PacketManager;

import java.util.List;

public class PacketEncoder extends MessageToMessageEncoder<Packet> implements CloneableHandler {

    @Override
    public void encode(ChannelHandlerContext ctx, Packet packet, List<Object> list) throws Exception {
        final ByteBuf byteBuf = ctx.alloc().buffer();

        final int packetID = PacketManager.getID(packet.getClass());
        byteBuf.writeInt(packetID);

        packet.preWrite(byteBuf);

        packet.write(byteBuf);
        list.add(byteBuf);
    }

    @Override
    public CloneableHandler copy() {
        return new PacketEncoder();
    }

    @Override
    public int getPriority() {
        return 0;
    }
}
