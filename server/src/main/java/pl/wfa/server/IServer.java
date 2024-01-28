package pl.wfa.server;

import pl.wfa.common.packet.Packet;

public interface IServer {

    void start();

    void stop() throws InterruptedException;

    void broadcastPacket(final Packet packet);

}
