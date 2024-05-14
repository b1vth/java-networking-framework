package pl.wfa;

import org.apache.commons.io.FileUtils;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import pl.wfa.client.Client;
import pl.wfa.client.event.ConnectionStateChangeEvent;
import pl.wfa.common.connection.Connection;
import pl.wfa.common.logger.LogManager;
import pl.wfa.common.packet.Packet;
import pl.wfa.common.packet.impl.ExamplePacket;

import java.util.concurrent.atomic.AtomicBoolean;

public class ClientPerformanceTest {

    private static final long REPEATS = 5;
    private static final long PACKET_COUNT = 1_000_000;
    private static final int BYTES = 1000;
    private static final String payload = "0".repeat(BYTES);
    private final AtomicBoolean waitForResponse = new AtomicBoolean(false);
    private static final Packet packetToSend = new ExamplePacket(payload);


    public static void main(String[] args) {
        EventBus.getDefault().register(new ClientPerformanceTest());
        final Client client = Client.builder()
                .ip("127.0.0.1")
                .port(8889)
                .addEventHandler(false)
                .build();

        client.connect().thenRun(() ->
                LogManager.getLogger().info("Connected")
        );
    }

    @Subscribe(threadMode = ThreadMode.ASYNC)
    public void onAuth(ConnectionStateChangeEvent connectionStateChangeEvent) {
        LogManager.getLogger().info(connectionStateChangeEvent.getNewConnectionState());
        if (connectionStateChangeEvent.getNewConnectionState() == Connection.ConnectionState.AUTHENTICATED) {
            for (int j = 0; j < REPEATS; j++) {
                Helpers.START_TIME = System.currentTimeMillis();
                for (int i = 0; i < PACKET_COUNT; i++)
                    connectionStateChangeEvent.getConnection().sendPacket(packetToSend);
                waitForResponse.set(true);
                while (waitForResponse.get()) {
                }
            }
        }
    }

    @Subscribe
    public void onPacket(ExamplePacket testPacket) {
        writeResults(Helpers.TIME_IN_SECONDS);
    }

    @Subscribe(priority = 1)
    public void count(ExamplePacket examplePacket) {
        Helpers.END_TIME = System.currentTimeMillis();
        Helpers.TIME_IN_SECONDS = ((Helpers.END_TIME - Helpers.START_TIME) / 1000);
        waitForResponse.set(false);
    }

    public void writeResults(long timeSeconds) {
        LogManager.getLogger().info("Elapsed: " + (timeSeconds) + " seconds, avg: " + (PACKET_COUNT / (timeSeconds <= 1 ? 1 : timeSeconds)) + "/s, avg MBpS: " + (((BYTES * PACKET_COUNT) / Math.pow(1024, 2)) / timeSeconds) + ", Total size: " + FileUtils.byteCountToDisplaySize(BYTES * PACKET_COUNT));
    }
}
