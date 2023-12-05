package me.bifu.common.netty.handler.encoder;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;
import me.bifu.common.exception.PacketNotFullyReadException;
import me.bifu.common.logger.LogManager;
import me.bifu.common.netty.handler.CloneableHandler;
import me.bifu.common.packet.Packet;
import me.bifu.common.packet.PacketManager;
import me.bifu.common.util.StackTraceUtil;

import java.util.List;
import java.util.UUID;

public class PacketDecoder extends MessageToMessageDecoder<ByteBuf> implements CloneableHandler {

    @Override
    public void decode(ChannelHandlerContext ctx, ByteBuf msg, List<Object> list) throws Exception {
        try {
            final boolean withServerID = msg.readBoolean();

            final UUID clientUUID;
            if (withServerID) clientUUID = new UUID(msg.readLong(), msg.readLong());
            else clientUUID = null;

            final int packetID = msg.readInt();

            final Packet packet = PacketManager.getPacket(packetID);

            final boolean isCallback = msg.readBoolean();

            if (packet != null) {
                if (withServerID) packet.setClientUniqueId(clientUUID);
                if (isCallback) packet.setCallbackUniqueId(new UUID(msg.readLong(), msg.readLong()));
                packet.read(msg);
                list.add(packet);
                if (msg.readableBytes() > 0) {
                    throw new PacketNotFullyReadException("Packet " + packet.getClass().getName() + " had been not fully read!");
                }
            }
        } catch (Exception e) {
            LogManager.getLogger().error(String.format("Encountered deserialization exception: {%s}", StackTraceUtil.stackTraceToString(e)));
        }
    }

    @Override
    public CloneableHandler copy() {
        return new PacketDecoder();
    }

    @Override
    public int getPriority() {
        return 0;
    }
}
