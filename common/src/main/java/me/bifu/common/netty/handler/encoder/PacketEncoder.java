package me.bifu.common.netty.handler.encoder;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageEncoder;
import me.bifu.common.packet.Packet;
import me.bifu.common.packet.PacketManager;

import java.util.List;

public class PacketEncoder extends MessageToMessageEncoder<Packet> {

    @Override
    public void encode(ChannelHandlerContext ctx, Packet packet, List<Object> list) throws Exception {
        final ByteBuf out = ctx.alloc().buffer();

        final int packetID = PacketManager.getID(packet.getClass());
        /*final boolean withServerID = packet.getServerID() != null;
        out.writeBoolean(withServerID);

        if (!withServerID) {
            Logger.getLogger().log(Level.WARN, "Encoding packet without serverID, probably wrong method to send Packet!");
        } else {
            out.writeLong(packet.getServerID().getMostSignificantBits());
            out.writeLong(packet.getServerID().getLeastSignificantBits());
        }*/

        out.writeInt(packetID);
        out.writeBoolean(packet.getCallbackUUID() != null);
        if (packet.getCallbackUUID() != null) {
            out.writeLong(packet.getCallbackUUID().getMostSignificantBits());
            out.writeLong(packet.getCallbackUUID().getLeastSignificantBits());
        }

        packet.write(out);
        list.add(out);
    }
}