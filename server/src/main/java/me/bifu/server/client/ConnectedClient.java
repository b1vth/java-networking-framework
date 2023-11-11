package me.bifu.server.client;

import io.netty.channel.Channel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import me.bifu.common.connection.Connection;
import me.bifu.common.netty.handler.encryption.DecryptionHandler;
import me.bifu.common.netty.handler.encryption.EncryptionHandler;
import me.bifu.common.packet.Packet;

import javax.crypto.SecretKey;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

@RequiredArgsConstructor
@Setter
@Getter
public class ConnectedClient implements Connection {

    private final UUID uniqueId;
    private final Channel channel;
    private ConnectionState connectionState;

    @Override
    public UUID getUniqueId() {
        return uniqueId;
    }

    @Override
    public void sendPacket(Packet packet) {
        channel.writeAndFlush(packet);
    }

    @Override
    public void close() throws InterruptedException, ExecutionException {
        channel.close().await();
    }

    public void enableEncryption(final SecretKey secretKey) {
        this.channel.pipeline().addBefore("packetDecoder", "decrypt", new DecryptionHandler(secretKey));
        this.channel.pipeline().addBefore("packetDecoder", "encrypt", new EncryptionHandler(secretKey));
    }
}
