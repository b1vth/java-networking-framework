package me.bifu.server.listener;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import me.bifu.common.connection.Connection;
import me.bifu.common.packet.impl.ConnectionStateChangePacket;
import me.bifu.common.packet.impl.EncryptionResponsePacket;
import me.bifu.server.client.ClientHolder;
import org.greenrobot.eventbus.Subscribe;

import java.security.KeyPair;

@RequiredArgsConstructor
public class EncryptionResponsePacketListener {

    private final KeyPair serverKeyPair;
    private final ClientHolder clientHolder;

    @Subscribe
    @SneakyThrows
    public void onEncryptionResponse(final EncryptionResponsePacket packet) {
        System.out.println("Received encryption response packet!");
        clientHolder.getData(packet.getClientUniqueId()).ifPresent(connection -> {
            connection.enableEncryption(packet.getSecretKeyFromEncryptedByteArray(serverKeyPair.getPrivate()));
            try {
                Thread.sleep(2000);
                connection.sendPacket(new ConnectionStateChangePacket(Connection.ConnectionState.AUTHENTICATED));
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
    }
}
