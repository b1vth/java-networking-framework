package pl.wfa.common.packet.impl;

import io.netty.buffer.ByteBuf;
import pl.wfa.common.packet.Packet;

public class PrepareTCPChannelPacket extends Packet {

    public PrepareTCPChannelPacket() {
        super.systemPacket = true;
    }

    @Override
    public void write(ByteBuf byteBuf) {

    }

    @Override
    public void read(ByteBuf byteBuf) {

    }
}
