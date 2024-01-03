package me.bifu.common.packet.impl;

import io.netty.buffer.ByteBuf;
import lombok.Getter;
import me.bifu.common.packet.Packet;

@Getter
public class ClientVerificationResponsePacket extends Packet {

    private long response;

    public ClientVerificationResponsePacket(long response) {
        super.systemPacket = true;
        this.response = response;
    }

    public ClientVerificationResponsePacket() {
        super.systemPacket = true;
    }

    @Override
    public void write(ByteBuf byteBuf) {
        writeVarLong(byteBuf, response);
    }

    @Override
    public void read(ByteBuf byteBuf) {
        this.response = readVarLong(byteBuf);
    }
}
