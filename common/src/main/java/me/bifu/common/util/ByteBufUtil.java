package me.bifu.common.util;

import io.netty.buffer.ByteBuf;

public class ByteBufUtil {

    private ByteBufUtil() {}

    public static void printByteArray(ByteBuf byteBuf) {
        int readerIndex = byteBuf.readerIndex();
        byte[] byteArray = new byte[byteBuf.readableBytes()];
        byteBuf.readBytes(byteArray);
        for (byte b : byteArray) System.out.print(b + " ");

        byteBuf.readerIndex(readerIndex);
        System.out.println();
    }
}
