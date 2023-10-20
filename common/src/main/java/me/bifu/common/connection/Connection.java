package me.bifu.common.connection;

import me.bifu.common.packet.Packet;

import java.util.UUID;

public interface Connection {

    UUID getUniqueId();
    void sendPacket(final Packet packet);
    void close();
}
