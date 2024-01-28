package pl.wfa;

import org.greenrobot.eventbus.ThreadMode;
import pl.wfa.client.Client;
import pl.wfa.client.handler.DefaultErrorHandler;
import pl.wfa.common.callback.Callback;
import pl.wfa.common.callback.CallbackCreator;
import pl.wfa.common.callback.ClientAdapter;
import pl.wfa.common.logger.LogManager;
import pl.wfa.common.packet.Packet;
import pl.wfa.common.packet.impl.ClientVerificationResponsePacket;
import pl.wfa.common.packet.impl.TestPacket;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.concurrent.TimeoutException;

public class ClientTest {

    private static final long PACKET_COUNT = 100_000;

    static long start;
    static long end;
    static long timeSeconds;
    private static final int BYTES = 5/*Short.MAX_VALUE*/;
    private static final String payload = "0".repeat(BYTES);

    private final Client client;

    public ClientTest() {
        EventBus.getDefault().register(this);
        this.client = Client.builder()
                .ip("127.0.0.1")
                .port(8888)
                .workerGroupThreadCount(4)
                .addCallbackHandler()
                .addEventHandler(false)
                .addAdditionalTcpHandler("default-error-handler", new DefaultErrorHandler())
                .build();
    }

    public static void main(String[] args) {
        ClientTest clientTest = new ClientTest();

        clientTest.client.connect().thenRun(() -> {
            LogManager.getLogger().info("Successfully connected!");
            clientTest.client.sendPacket(new ClientVerificationResponsePacket(Client.getCLIENT_VERSION().hashCode()));
            final Packet packetToSend = new TestPacket(payload);
            start = System.currentTimeMillis();
            for(int i = 0; i < PACKET_COUNT; i++) {
                clientTest.client.sendPacket(packetToSend);
            }
        });

        while (true) {
            Thread.yield();
        }
    }

    @Subscribe(threadMode = ThreadMode.ASYNC)
    public void onPacket(TestPacket testPacket) {
        end = System.currentTimeMillis();
        timeSeconds = ((end - start) / 1000);
        LogManager.getLogger().info("Elapsed -ST: " + (timeSeconds) + "seconds, avg: " + (PACKET_COUNT / (timeSeconds <= 1 ? 1 : timeSeconds)) + "/s, avg MBpS: " + (((BYTES * PACKET_COUNT) / Math.pow(1024, 2)) / timeSeconds) + "/s, Total GB: " + ((BYTES * PACKET_COUNT) / Math.pow(1024, 3)));
    }
}
