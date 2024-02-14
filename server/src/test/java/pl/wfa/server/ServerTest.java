package pl.wfa.server;

import com.sun.management.OperatingSystemMXBean;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.prometheus.PrometheusMeterRegistry;
import lombok.Getter;
import org.greenrobot.eventbus.ThreadMode;
import pl.wfa.common.logger.LogManager;
import pl.wfa.common.packet.impl.ExamplePacket;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import pl.wfa.server.client.ClientHolder;

import java.lang.management.ManagementFactory;
import java.util.concurrent.atomic.AtomicInteger;

public class ServerTest {

    private static AtomicInteger RECEIVED_PACKETS = new AtomicInteger(0);

    private static final int PACKET_COUNT = 100000;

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
                .bossGroupThreadCount(4)
                .workerGroupThreadCount(8)
                .addClientCreationHandler()
                .addEventHandler(true)
                .encryptionEnabled(true)
                .defaultErrorHandlerEnabled(true)
                .build();

        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(1000);
                    LogManager.getLogger().info("Connected Clients: " + server.getClientHolder().getData().size());
                    LogManager.getLogger().info("Received Packets: " + RECEIVED_PACKETS.get());

                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        }).start();

        /*final Server server2 = Server.builder()
                .ip("0.0.0.0")
                .port((short) 8890)
                .bossGroupThreadCount(1)
                .workerGroupThreadCount(4)
                .addClientCreationHandler()
                .addEventHandler(true)
                .encryptionEnabled(false)
                .defaultErrorHandlerEnabled(true)
                .build();

        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(1000);
                    LogManager.getLogger().info("Connected Clients: " + server2.getClientHolder().getData().size());
                    LogManager.getLogger().info("Received Packets: " + RECEIVED_PACKETS.get());

                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        }).start();*/


        server.start();
       // server2.start();
    }

    @Subscribe
    public void onTest(ExamplePacket testPacket) {
        RECEIVED_PACKETS.incrementAndGet();
        if (RECEIVED_PACKETS.get() >= PACKET_COUNT) {
            RECEIVED_PACKETS.set(0);
            clientHolder.getData(testPacket.getClientUniqueId()).ifPresent(client -> client.sendPacket(new ExamplePacket("")));
        }
    }
}
