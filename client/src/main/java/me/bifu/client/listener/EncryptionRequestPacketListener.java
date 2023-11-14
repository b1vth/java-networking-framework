package me.bifu.client.listener;

import lombok.RequiredArgsConstructor;
import me.bifu.common.connection.Connection;
import me.bifu.common.encryption.CryptManager;
import me.bifu.common.packet.impl.EncryptionRequestPacket;
import me.bifu.common.packet.impl.EncryptionResponsePacket;
import org.greenrobot.eventbus.Subscribe;

import javax.crypto.SecretKey;
import java.util.Arrays;

@RequiredArgsConstructor
public class EncryptionRequestPacketListener {

    private final Connection connection;

    @Subscribe
    public void onEncryptionRequest(final EncryptionRequestPacket packet) {
        final SecretKey secretKey = CryptManager.generateAESSharedKey();
        connection.sendPacket(new EncryptionResponsePacket(secretKey, packet.getPublicKey()));
        connection.enableEncryption(secretKey);
    }
}
