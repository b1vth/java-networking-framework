package pl.wfa.common.packet.impl;

import io.netty.buffer.ByteBuf;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import pl.wfa.common.packet.Packet;

@AllArgsConstructor
@Getter
@ToString
public class ClientVerificationRequestPacket extends Packet {

    private int data;


    public ClientVerificationRequestPacket() {
        super.systemPacket = true;
    }
    @Override
    public void write(ByteBuf byteBuf) {
        writeVarInt(byteBuf, data);
    }

    @Override
    public void read(ByteBuf byteBuf) {
        this.data = readVarInt(byteBuf);
    }
}
