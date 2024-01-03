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

public class PacketDecoder extends MessageToMessageDecoder<ByteBuf> implements CloneableHandler {

    @Override
    public void decode(ChannelHandlerContext ctx, ByteBuf byteBuf, List<Object> list) throws Exception {
        try {

            final int packetID = byteBuf.readInt();
            final Packet packet = PacketManager.getPacket(packetID);

            if (packet != null) {
                packet.preRead(byteBuf);

                packet.read(byteBuf);

                if (byteBuf.readableBytes() > 0) {
                    throw new PacketNotFullyReadException("Packet " + getClass().getName() + " had been not fully read!");
                }

                list.add(packet);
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
