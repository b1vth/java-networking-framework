package me.bifu.server.listener;

import lombok.RequiredArgsConstructor;
import me.bifu.common.connection.Connection;
import me.bifu.common.packet.impl.ConnectionStateChangePacket;
import me.bifu.common.packet.impl.EncryptionRequestPacket;
import me.bifu.server.event.PostClientVerificationEvent;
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
        event.getConnection().sendPacket(new EncryptionRequestPacket(serverKeyPair.getPublic()));
        //event.connection().sendPacket();
    }
}
