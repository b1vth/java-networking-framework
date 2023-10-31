package me.bifu.common.callback;

import lombok.Getter;
import lombok.Setter;
import me.bifu.common.connection.Connection;
import me.bifu.common.packet.Packet;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Getter
@Setter
public class CallbackCreator<T extends Packet> {

    private final CompletableFuture<T> completableFuture = new CompletableFuture<>();
    private Connection connection;
    private Packet packet;

    public CompletableFuture<T> make(Connection connection, Packet packet) {
        if (packet.getCallbackUniqueId() == null) packet.setCallbackUniqueId(UUID.randomUUID());
        setPacket(packet);
        setConnection(connection);
        sendAndPush();
        return completableFuture;
    }
    public void sendAndPush() {
        ClientAdapter.getCallbackCatcher().push(packet.getCallbackUniqueId(),this);
        connection.sendPacket(packet);
    }
}
