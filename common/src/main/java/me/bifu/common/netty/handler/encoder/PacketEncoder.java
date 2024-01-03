package me.bifu.common.netty.handler.encoder;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageEncoder;
import me.bifu.common.netty.handler.CloneableHandler;
import me.bifu.common.packet.Packet;
import me.bifu.common.packet.PacketManager;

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