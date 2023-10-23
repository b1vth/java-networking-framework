package me.bifu.server;

import me.bifu.server.netty.handler.tcp.ClientVerificationHandler;

public class ServerTest {

    public static void main(String[] args) {
        Server server = Server.builder()
                .ip("0.0.0.0")
                .port((short) 8888)
                .bossGroupThreadCount(1)
                .workerGroupThreadCount(4)
                .addClientVerificationHandler()
                .build();

        server.start();
    }
}
