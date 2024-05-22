package pl.wfa.server;

import com.sun.management.OperatingSystemMXBean;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.prometheus.PrometheusMeterRegistry;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;
import pl.wfa.common.logger.LogManager;
import pl.wfa.common.packet.impl.ExamplePacket;
import pl.wfa.server.client.ClientHolder;

import java.lang.management.ManagementFactory;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

public class ServerTest {

  //  private static final AtomicInteger RECEIVED_PACKETS = new AtomicInteger(0);
  private static final int PACKET_COUNT = 1_000_000;

    private static final Map<UUID, AtomicInteger> RECEIVED_PACKET_MAP = new HashMap<>();

    private static ClientHolder clientHolder;

    private void registerCustomPrometheusMetrics(PrometheusMeterRegistry prometheusRegistry) {
        final OperatingSystemMXBean osBean = (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
        Gauge.builder("system_total_memory", () -> osBean.getTotalPhysicalMemorySize() / (1024.0 * 1024 * 1024)).register(prometheusRegistry);
    }

    public static void main(String[] args) {
        EventBus.getDefault().register(new ServerTest());

        final Server server = Server.builder()
                .ip("0.0.0.0")
                .port((short) 8889)
                .useLeakDetector(false)
                .bossGroupThreadCount(4)
                .workerGroupThreadCount(8)
                .addClientCreationHandler()
                .addEventHandler(false)
                .encryptionEnabled(false)
                .defaultErrorHandlerEnabled(true)
                .build();

        clientHolder = server.getClientHolder();

        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(1000);
                    LogManager.getLogger().info("Connected Clients: " + server.getClientHolder().getData().size());
                    LogManager.getLogger().info("Received Packets: " + RECEIVED_PACKET_MAP.values().stream().mapToInt(AtomicInteger::get).sum());

                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        }).start();

        server.start();
    }

    @Subscribe(threadMode = ThreadMode.BACKGROUND)
    public void onTest(ExamplePacket testPacket) {

        if (!RECEIVED_PACKET_MAP.containsKey(testPacket.getClientUniqueId()))
            RECEIVED_PACKET_MAP.put(testPacket.getClientUniqueId(), new AtomicInteger(0));

        AtomicInteger RECEIVED_PACKETS = RECEIVED_PACKET_MAP.get(testPacket.getClientUniqueId());

        RECEIVED_PACKETS.incrementAndGet();

        if (RECEIVED_PACKETS.get() >= PACKET_COUNT) {
            RECEIVED_PACKETS.set(0);
            clientHolder.getData(testPacket.getClientUniqueId()).ifPresent(client -> client.sendPacket(new ExamplePacket("")));
        }
    }
}
