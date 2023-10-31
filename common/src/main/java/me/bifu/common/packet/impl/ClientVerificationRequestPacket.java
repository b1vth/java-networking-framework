package me.bifu.common.packet.impl;

import io.netty.buffer.ByteBuf;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import me.bifu.common.packet.Packet;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@ToString
public class ClientVerificationRequestPacket extends Packet {

    private int data;

    @Override
    public void write(ByteBuf byteBuf) {
        writeVarInt(byteBuf, data);
    }

    @Override
    public void read(ByteBuf byteBuf) {
        this.data = readVarInt(byteBuf);
    }
}
