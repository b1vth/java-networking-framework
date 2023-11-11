package me.bifu.common.connection;

import me.bifu.common.packet.Packet;

import javax.crypto.SecretKey;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

public interface Connection {

    UUID getUniqueId();
    void sendPacket(final Packet packet);
    void close() throws InterruptedException, ExecutionException;

    void enableEncryption(SecretKey secretKey);

    void setConnectionState(ConnectionState connectionState);

    ConnectionState getConnectionState();

    enum ConnectionState {
        PRE_AUTH,
        PRE_ENCRYPTION,
        AUTHENTICATED
    }
}
