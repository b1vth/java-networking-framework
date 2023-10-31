package me.bifu.common.packet.impl;

import io.netty.buffer.ByteBuf;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import me.bifu.common.packet.Packet;

@AllArgsConstructor
@NoArgsConstructor
@Getter
public class ClientVerificationResponsePacket extends Packet {

    private long response;
    @Override
    public void write(ByteBuf byteBuf) {
        writeVarLong(byteBuf, response);
    }

    @Override
    public void read(ByteBuf byteBuf) {
        this.response = readVarLong(byteBuf);
    }
}
