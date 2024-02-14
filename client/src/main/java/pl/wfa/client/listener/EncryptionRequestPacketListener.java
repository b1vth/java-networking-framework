package pl.wfa.client.listener;

import lombok.RequiredArgsConstructor;
import pl.wfa.common.connection.Connection;
import pl.wfa.common.encryption.CryptManager;
import pl.wfa.common.packet.impl.EncryptionRequestPacket;
import pl.wfa.common.packet.impl.EncryptionResponsePacket;
import org.greenrobot.eventbus.Subscribe;

import javax.crypto.SecretKey;

@RequiredArgsConstructor
public class EncryptionRequestPacketListener {

    private final Connection connection;

    @Subscribe
    public void onEncryptionRequest(final EncryptionRequestPacket packet) {
        final SecretKey secretKey = CryptManager.generateAESSharedKey();
        connection.sendPacket(new EncryptionResponsePacket(secretKey, packet.getPublicKey()));
        connection.enableEncryption(secretKey);

        connection.getChannel().pipeline().forEach(entry -> {
            System.out.println(entry.getKey());
        });
    }
}
