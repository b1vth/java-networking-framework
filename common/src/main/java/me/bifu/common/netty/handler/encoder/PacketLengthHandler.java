package me.bifu.common.netty.handler.encoder;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.EmptyByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageCodec;
import me.bifu.common.netty.handler.CloneableHandler;

import java.util.List;

public class PacketLengthHandler extends ByteToMessageCodec<ByteBuf> implements CloneableHandler {

    @Override
    protected void encode(ChannelHandlerContext ctx, ByteBuf msg, ByteBuf out) throws Exception {
        int length = msg.readableBytes();
        out.ensureWritable(4 + length);
        out.writeInt(length);
        out.writeBytes(msg);
    }

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        if (in instanceof EmptyByteBuf || in.readableBytes() < 4) {
            return;
        }
        in.markReaderIndex();
        int length = in.readInt();
        if(length > in.readableBytes()) {
            in.resetReaderIndex();
            return;
        }
        ByteBuf packet = ctx.alloc().buffer(length);
        in.readBytes(packet, length);
        out.add(packet);
    }

    @Override
    public CloneableHandler copy() {
        return new PacketLengthHandler();
    }

    @Override
    public int getPriority() {
        return 0;
    }
}