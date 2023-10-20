package me.bifu.server;

import me.bifu.common.packet.Packet;

public interface IServer {

    void start();

    void stop() throws InterruptedException;

    void broadcastPacket(final Packet packet);

}
