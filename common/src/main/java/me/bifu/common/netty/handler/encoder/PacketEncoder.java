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
        final ByteBuf out = ctx.alloc().buffer();

        final int packetID = PacketManager.getID(packet.getClass());
        final boolean withServerID = packet.getClientUniqueId() != null;
        out.writeBoolean(withServerID);

        if (!withServerID) {
            //Logger.getLogger().log(Level.WARN, "Encoding packet without serverID, probably wrong method to send Packet!");
        } else {
            out.writeLong(packet.getClientUniqueId().getMostSignificantBits());
            out.writeLong(packet.getClientUniqueId().getLeastSignificantBits());
        }

        out.writeInt(packetID);
        out.writeBoolean(packet.getCallbackUniqueId() != null);
        if (packet.getCallbackUniqueId() != null) {
            out.writeLong(packet.getCallbackUniqueId().getMostSignificantBits());
            out.writeLong(packet.getCallbackUniqueId().getLeastSignificantBits());
        }

        packet.write(out);
        list.add(out);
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