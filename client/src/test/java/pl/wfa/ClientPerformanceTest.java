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
import pl.wfa.common.packet.impl.ClientVerificationResponsePacket;
import pl.wfa.common.packet.impl.ExamplePacket;

import java.util.concurrent.atomic.AtomicBoolean;

public class ClientPerformanceTest {

    private static final long REPEATS = 5;
    private static final long PACKET_COUNT = 100_000;
    private static final int BYTES = 500;
    private static final String payload = "TEST".repeat(BYTES);
    private final AtomicBoolean waitForResponse = new AtomicBoolean(false);

    private static long start;
    private static long end;
    private static long timeSeconds;

    public static void main(String[] args) {
        EventBus.getDefault().register(new ClientPerformanceTest());
        final Client client = Client.builder()
                .ip(args.length > 0 ? args[0] : "192.168.2.58")
                .port(args.length > 1 ? Integer.parseInt(args[1]): 8889)
                .workerGroupThreadCount(4)
                .addCallbackHandler()
                .addEventHandler(false)
                .build();

        client.connect().thenRun(() -> {
            LogManager.getLogger().info("Connected");
            client.sendPacket(new ClientVerificationResponsePacket(Client.getCLIENT_VERSION().hashCode()));
        });
    }

    @Subscribe(threadMode = ThreadMode.ASYNC)
    public void onAuth(ConnectionStateChangeEvent connectionStateChangeEvent) {
        LogManager.getLogger().info("{}", connectionStateChangeEvent.getNewConnectionState());
        if (connectionStateChangeEvent.getNewConnectionState() == Connection.ConnectionState.AUTHENTICATED) {
            LogManager.getLogger().info("AUTHENTICATED");
            final Packet packetToSend = new ExamplePacket(payload);

            for (int j = 0; j < REPEATS; j++) {
                start = System.currentTimeMillis();
                for (int i = 0; i < PACKET_COUNT; i++) {
                    connectionStateChangeEvent.getConnection().sendPacket(packetToSend);
                }
                LogManager.getLogger().info("Sent {} packets in {} miliseconds", PACKET_COUNT, (System.currentTimeMillis() - start));
                waitForResponse.set(true);
                while (waitForResponse.get()) {}
            }

        }
    }

    @Subscribe
    public void onPacket(ExamplePacket testPacket) {
        end = System.currentTimeMillis();
        timeSeconds = ((end - start) / 1000);
        LogManager.getLogger().info("Elapsed -ST: " + (timeSeconds) + " seconds, avg: " + (PACKET_COUNT / (timeSeconds <= 1 ? 1 : timeSeconds)) + "/s, avg MBpS: " + (((BYTES * PACKET_COUNT) / Math.pow(1024, 2)) / timeSeconds) + ", Total size: " + FileUtils.byteCountToDisplaySize(BYTES * PACKET_COUNT));
        waitForResponse.set(false);
    }
}
