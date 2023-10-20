package me.bifu.client;

import java.util.concurrent.CompletableFuture;

public interface IClient {

    CompletableFuture<Boolean> connect();

    CompletableFuture<Boolean> disconnect();
}
