package pl.wfa;

import org.apache.commons.io.FileUtils;
import org.greenrobot.eventbus.ThreadMode;
import pl.wfa.client.Client;
import pl.wfa.client.event.ConnectionStateChangeEvent;
import pl.wfa.client.handler.DefaultErrorHandler;
import pl.wfa.common.callback.CallbackCreator;
import pl.wfa.common.connection.Connection;
import pl.wfa.common.logger.LogManager;
import pl.wfa.common.packet.Packet;
import pl.wfa.common.packet.impl.ClientVerificationResponsePacket;
import pl.wfa.common.packet.impl.ExamplePacket;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public class ClientTest {

    private static final List<ClientTest> clients = new LinkedList<>();

    private static final long CLIENTS_COUNT = 1;
    private static final long REPEATS = 5;
    private static final long PACKET_COUNT = 100_000;
    private static final int BYTES = 200;
    private static final String payload = "TEST".repeat(BYTES);

    static long start;
    static long end;
    static long timeSeconds;

    private final AtomicBoolean waitForResponse = new AtomicBoolean(false);

    private final Client client;

    public ClientTest() {
        EventBus.getDefault().register(this);
        this.client = Client.builder()
                .ip("127.0.0.1")
                .port(8889)
                .workerGroupThreadCount(4)
                .addCallbackHandler()
                .addEventHandler(false)
                .addAdditionalTcpHandler("default-error-handler", new DefaultErrorHandler())
                .build();
    }

    public static void main(String[] args) {
        for(int i = 0; i < CLIENTS_COUNT; i++) {
            ClientTest clientTest = new ClientTest();
            clients.add(clientTest);
            clientTest.client.connect().thenRun(() -> {
                LogManager.getLogger().info("Connected");
                clientTest.client.sendPacket(new ClientVerificationResponsePacket(Client.getCLIENT_VERSION().hashCode()));
                clientTest.client.sendPacket(new ExamplePacket("example"));
            });

            try {
                Thread.sleep(10000);
                final Packet packetToSend = new ExamplePacket(payload);

                clients.forEach(client -> {
                    client.client.sendPacket(packetToSend);
                });
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

        while (true) {
            Thread.yield();
        }
    }

    @Subscribe(threadMode = ThreadMode.ASYNC)
    public void onAuth(ConnectionStateChangeEvent connectionStateChangeEvent) {
        if (connectionStateChangeEvent.getNewConnectionState() == Connection.ConnectionState.AUTHENTICATED) {
            final Packet packetToSend = new ExamplePacket(payload);
            for (int j = 0; j < REPEATS; j++) {
                start = System.currentTimeMillis();
                for (int i = 0; i < PACKET_COUNT; i++) {
                    connectionStateChangeEvent.getConnection().sendPacket(packetToSend);
                }
                LogManager.getLogger().info("Sent {} packets in {} miliseconds", PACKET_COUNT, (System.currentTimeMillis() - start));
                waitForResponse.set(true);
                while (waitForResponse.get()) {
                }
            }
        }
    }

    @Subscribe
    public void onPacket(ExamplePacket testPacket) {
        end = System.currentTimeMillis();
        timeSeconds = ((end - start) / 1000);
        LogManager.getLogger().info("Elapsed -ST: " + (timeSeconds) + " seconds, avg: " + (PACKET_COUNT / (timeSeconds <= 1 ? 1 : timeSeconds)) + "/s, avg MBpS: " + (((BYTES * PACKET_COUNT) / Math.pow(1024, 2)) / timeSeconds) + ", Total size: " + FileUtils.byteCountToDisplaySize(BYTES * PACKET_COUNT));
        LogManager.getLogger().info("Elapsed -ST: " + (timeSeconds) + " milliseconds, avg: " + (PACKET_COUNT / (end - start)) + "/s, avg MBpMS: " + (((BYTES * PACKET_COUNT) / Math.pow(1024, 2)) / (end - start)) + ", Total size: " + FileUtils.byteCountToDisplaySize(BYTES * PACKET_COUNT));
        waitForResponse.set(false);
    }
}
