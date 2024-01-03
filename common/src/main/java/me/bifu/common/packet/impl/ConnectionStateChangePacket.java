package me.bifu.common.packet.impl;

import io.netty.buffer.ByteBuf;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import me.bifu.common.connection.Connection;
import me.bifu.common.packet.Packet;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class ConnectionStateChangePacket extends Packet {

    private Connection.ConnectionState newConnectionState;

    @Override
    public void write(ByteBuf byteBuf) {
        writeEnum(byteBuf, newConnectionState);
    }

    @Override
    public void read(ByteBuf byteBuf) {
        this.newConnectionState = readEnum(byteBuf, Connection.ConnectionState.class);
    }
}
