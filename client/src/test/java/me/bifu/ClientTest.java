package me.bifu;

import me.bifu.client.Client;
import me.bifu.common.logger.LogManager;
import me.bifu.common.packet.impl.ClientVerificationResponsePacket;
import me.bifu.common.packet.impl.TestPacket;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

public class ClientTest {

    private static final long PACKET_COUNT = 200 ;

    static long start;
    static long end;
    static long timeSeconds;
    private static final int BYTES = 5/*Short.MAX_VALUE*/;
    private static final String payload = "0".repeat(BYTES);

    private final Client client;

    public ClientTest() {
        EventBus.getDefault().register(this);
        client = Client.builder()
                .ip("127.0.0.1")
                .port(8888)
                .workerGroupThreadCount(4)
                .addCallbackHandler()
                .addEventHandler(false)
                .enableDefaultErrorHandler(true)
                .build();
    }

    public static void main(String[] args) {
        ClientTest clientTest = new ClientTest();

        clientTest.client.connect().thenRun(() -> {
            LogManager.getLogger().info("Successfully connected!");
            clientTest.client.sendPacket(new ClientVerificationResponsePacket(Client.getCLIENT_VERSION().hashCode()));
            start = System.currentTimeMillis();

            for (int i = 0; i < PACKET_COUNT; i++) {
                clientTest.client.sendPacket(new TestPacket(payload));
            }

            // TODO: Check if new callback system works

            /*try {
                Thread.sleep(2000);
                for (int i = 0; i <= PACKET_COUNT; i++)
                    clientTest.client.sendPacket(new TestPacket("HELLO WORLD!"));
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }*/

        });

        while (true) {
            Thread.yield();
        }
    }

    @Subscribe
    public void onPacket(TestPacket testPacket) {
        end = System.currentTimeMillis();
        timeSeconds = ((end - start) / 1000);
        System.out.println("Elapsed -ST: " + (timeSeconds) + "seconds, avg: " + (PACKET_COUNT / (timeSeconds <= 1 ? 1 : timeSeconds)) + "/s, avg MBpS: " + (((BYTES * PACKET_COUNT) / Math.pow(1024, 2)) / timeSeconds) + "/s, Total GB: " + ((BYTES * PACKET_COUNT) / Math.pow(1024, 3)));
    }
}
