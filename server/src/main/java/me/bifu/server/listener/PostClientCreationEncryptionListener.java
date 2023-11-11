package me.bifu.server.listener;

import lombok.RequiredArgsConstructor;
import me.bifu.common.connection.Connection;
import me.bifu.common.packet.impl.EncryptionRequestPacket;
import me.bifu.server.event.PostClientCreationEvent;
import org.greenrobot.eventbus.Subscribe;

import java.security.KeyPair;

@RequiredArgsConstructor
public class PostClientCreationEncryptionListener {

    private final KeyPair serverKeyPair;

    @Subscribe
    public void onPostCreation(PostClientCreationEvent event) {
        event.connection().setConnectionState(Connection.ConnectionState.PRE_ENCRYPTION);
        event.connection().sendPacket(new EncryptionRequestPacket(serverKeyPair.getPublic()));
        //event.connection().sendPacket();
    }
}
