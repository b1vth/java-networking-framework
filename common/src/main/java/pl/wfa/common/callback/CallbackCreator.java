package pl.wfa.common.callback;

import lombok.Getter;
import lombok.Setter;
import pl.wfa.common.connection.Connection;
import pl.wfa.common.packet.Packet;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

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

    public CompletableFuture<T> make(Connection connection, Packet packet, int timeoutSeconds) {
        if (packet.getCallbackUniqueId() == null) packet.setCallbackUniqueId(UUID.randomUUID());
        setPacket(packet);
        setConnection(connection);
        sendAndPush();

        return completableFuture.orTimeout(timeoutSeconds, TimeUnit.SECONDS);
    }

    private void sendAndPush() {
        ClientAdapter.getCallbackCatcher().push(packet.getCallbackUniqueId(),this);
        connection.sendPacket(packet);
    }
}
