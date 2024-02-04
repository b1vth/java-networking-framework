package pl.wfa.common.packet.impl;

import io.netty.buffer.ByteBuf;
import lombok.Getter;
import pl.wfa.common.packet.Packet;

@Getter
public class DisconnectPacket extends Packet {

    private Reason reason;

    public DisconnectPacket(Reason reason) {
        super.systemPacket = true;
        this.reason = reason;
    }

    public DisconnectPacket() {
        super.systemPacket = true;
    }

    @Override
    public void write(ByteBuf byteBuf) {
        try {
            writeEnum(byteBuf, reason);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Override
    public void read(ByteBuf byteBuf) {
        this.reason = readEnum(byteBuf, Reason.class);
    }

    public enum Reason {
        AUTHENTICATION_TIMEOUT,
        EXCEPTION,
        WRONG_PACKET,
        WRONG_VERIFICATION_CODE
    }
}
