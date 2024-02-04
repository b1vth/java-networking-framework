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

import java.lang.management.ManagementFactory;
import java.util.concurrent.atomic.AtomicInteger;

public class ServerTest {

    @Getter
    private final Server server;

    static AtomicInteger RECEIVED_PACKETS = new AtomicInteger(0);

    private final static int PACKETS_TO_RECEIVE = 100_000;

    public ServerTest() {
        EventBus.getDefault().register(this);

        this.server = Server.builder()
                .ip("0.0.0.0")
                .port((short) 8889)
                .bossGroupThreadCount(1)
                .workerGroupThreadCount(4)
                .addClientCreationHandler()
                .addCallbackHandler()
                .addEventHandler(true)
                .encryptionEnabled(false)
                .defaultErrorHandlerEnabled(true)
                .build();

        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(1000);
                    LogManager.getLogger().info("Connected Clients: " + getServer().getClientHolder().getData().size());
                    LogManager.getLogger().info("Received Packets: " + RECEIVED_PACKETS.get());

                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        }).start();
    }

    private void registerCustomPrometheusMetrics(PrometheusMeterRegistry prometheusRegistry) {
        final OperatingSystemMXBean osBean = (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
        Gauge.builder("system_total_memory", () -> osBean.getTotalPhysicalMemorySize() / (1024.0 * 1024 * 1024)).register(prometheusRegistry);
    }

    public static void main(String[] args) {
        final ServerTest serverTest = new ServerTest();
        //serverTest.registerCustomPrometheusMetrics(serverTest.server.getPrometheusRegistry());
        serverTest.server.start();
    }

    /*@Subscribe(threadMode = ThreadMode.ASYNC)
    public void onExamplePacket(final ExamplePacket examplePacket) {
        LogManager.getLogger().info("Received example packet with data {}", examplePacket.getData());
    }*/

    /*@Subscribe(threadMode = ThreadMode.ASYNC)
    public void onExamplePacket(final ExamplePacket examplePacket) {
        if(!examplePacket.isCallback()) return;
        getServer().getClientHolder().getData(examplePacket.getClientUniqueId()).ifPresent(client -> {
            final Packet packetToReturn = new ExamplePacket("Callback").setCallbackUniqueId(examplePacket.getCallbackUniqueId());
            client.sendPacket(packetToReturn);
        });
    }
*/
    @Subscribe(threadMode = ThreadMode.BACKGROUND)
    public void onTest(ExamplePacket testPacket) {
        RECEIVED_PACKETS.incrementAndGet();

        if (RECEIVED_PACKETS.get() >= PACKETS_TO_RECEIVE) {
            RECEIVED_PACKETS.set(0);
            server.getClientHolder().getData(testPacket.getClientUniqueId()).ifPresent(client -> client.sendPacket(new ExamplePacket("")));
        }
    }
}
