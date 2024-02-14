package pl.wfa.server.listener;

import lombok.RequiredArgsConstructor;
import pl.wfa.common.connection.Connection;
import pl.wfa.common.packet.impl.ConnectionStateChangePacket;
import pl.wfa.common.packet.impl.EncryptionRequestPacket;
import pl.wfa.server.event.PostClientVerificationEvent;
import org.greenrobot.eventbus.Subscribe;

import java.security.KeyPair;

@RequiredArgsConstructor
public class PostClientVerificationEncryptionListener {

    private final KeyPair serverKeyPair;

    @Subscribe
    public void onPostVerification(PostClientVerificationEvent event) {
        if (event.getConnection() == null) return;
        event.getConnection().setConnectionState(Connection.ConnectionState.PRE_ENCRYPTION);
        event.getConnection().sendPacket(new ConnectionStateChangePacket(Connection.ConnectionState.PRE_ENCRYPTION));

        final EncryptionRequestPacket encryptionRequestPacket = new EncryptionRequestPacket(serverKeyPair.getPublic());
        encryptionRequestPacket.setClientUniqueId(event.getConnection().getUniqueId());
        event.getConnection().sendPacket(encryptionRequestPacket);
        //event.connection().sendPacket();
    }
}
