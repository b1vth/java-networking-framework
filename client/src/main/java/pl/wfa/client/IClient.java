package pl.wfa.client;

import pl.wfa.common.connection.Connection;

import java.util.concurrent.CompletableFuture;

public interface IClient extends Connection {

    CompletableFuture<Boolean> connect();
    CompletableFuture<Boolean> connect(String ip, int port);

    CompletableFuture<Boolean> disconnect() throws InterruptedException;
}
