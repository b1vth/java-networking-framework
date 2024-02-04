package pl.wfa.common.packet.impl;

import io.netty.buffer.ByteBuf;
import lombok.Getter;
import pl.wfa.common.packet.Packet;

@Getter
public class ClientVerificationResponsePacket extends Packet {

    private long response;

    public ClientVerificationResponsePacket(long response) {
        this.systemPacket = true;
        this.response = response;
    }

    public ClientVerificationResponsePacket(String version) {
        this.systemPacket = true;
        this.response = version.hashCode();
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
