package me.bifu.common.packet.impl;

import io.netty.buffer.ByteBuf;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import me.bifu.common.packet.Packet;

@AllArgsConstructor
@NoArgsConstructor
@Getter
public class TestPacket extends Packet {

    private String data;

    @Override
    public void write(ByteBuf byteBuf) {
        writeString(byteBuf, data);
    }

    @Override
    public void read(ByteBuf byteBuf) {
        this.data = readString(byteBuf);
    }
}
