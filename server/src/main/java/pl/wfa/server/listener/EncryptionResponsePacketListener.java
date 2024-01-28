package pl.wfa.server.listener;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import pl.wfa.common.connection.Connection;
import pl.wfa.common.packet.impl.ConnectionStateChangePacket;
import pl.wfa.common.packet.impl.EncryptionResponsePacket;
import pl.wfa.server.client.ClientHolder;
import org.greenrobot.eventbus.Subscribe;

import java.security.KeyPair;

@RequiredArgsConstructor
public class EncryptionResponsePacketListener {

    private final KeyPair serverKeyPair;
    private final ClientHolder clientHolder;

    @Subscribe
    @SneakyThrows
    public void onEncryptionResponse(final EncryptionResponsePacket packet) {
        clientHolder.getData(packet.getClientUniqueId()).ifPresent(connection -> {
            connection.enableEncryption(packet.getSecretKeyFromEncryptedByteArray(serverKeyPair.getPrivate()));
            connection.sendPacket(new ConnectionStateChangePacket(Connection.ConnectionState.AUTHENTICATED));
        });
    }
}
