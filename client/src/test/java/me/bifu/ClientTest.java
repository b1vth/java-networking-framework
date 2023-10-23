package me.bifu;

import me.bifu.client.Client;

public class ClientTest {

    public static void main(String[] args) throws Exception{
        Client client = Client.builder()
                .ip("127.0.0.1")
                .port(8888)
                .workerGroupThreadCount(4)
                .build();

        client.connect().thenRun(() -> {
            System.out.println("Successfully connected");
        });

        while(true) {
            Thread.yield();
        }
    }
}
