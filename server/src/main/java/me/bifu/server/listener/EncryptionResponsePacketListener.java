package me.bifu.server.listener;

import lombok.RequiredArgsConstructor;
import me.bifu.common.packet.impl.EncryptionResponsePacket;
import me.bifu.server.client.ClientHolder;
import org.greenrobot.eventbus.Subscribe;

import java.security.KeyPair;

@RequiredArgsConstructor
public class EncryptionResponsePacketListener {

    private final KeyPair serverKeyPair;
    private final ClientHolder clientHolder;

    @Subscribe
    public void onEncryptionResponse(final EncryptionResponsePacket packet) {
        System.out.println("Received encryption response packet!");
        clientHolder.getData(packet.getClientUniqueId()).ifPresent(connection -> {
            connection.enableEncryption(packet.getSecretKeyFromEncryptedByteArray(serverKeyPair.getPrivate()));
        });
    }
}
