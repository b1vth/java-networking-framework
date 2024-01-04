package me.bifu.server;

import com.sun.management.OperatingSystemMXBean;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.prometheus.PrometheusMeterRegistry;
import lombok.Getter;
import me.bifu.common.packet.impl.TestPacket;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.lang.management.ManagementFactory;
import java.util.concurrent.atomic.AtomicInteger;

public class ServerTest {

    @Getter
    private final Server server;

    static AtomicInteger receivedTestPackets = new AtomicInteger(0);

    private final static int PACKETS_TO_RECEIVE = 200;

    public ServerTest() {
        EventBus.getDefault().register(this);
        this.server = Server.builder()
                .ip("0.0.0.0")
                .port((short) 8888)
                .bossGroupThreadCount(1)
                .workerGroupThreadCount(4)
                .addClientCreationHandler()
                .addClientVerificationHandler()
                .addCallbackHandler()
                .addEventHandler(true)
                .prometheusEnabled(true)
                //.encryptionEnabled(true)
                .build();
    }

    private void registerCustomPrometheusMetrics(PrometheusMeterRegistry prometheusRegistry) {
        final OperatingSystemMXBean osBean = (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();

        Gauge.builder("system_total_memory", () -> osBean.getTotalPhysicalMemorySize() / (1024.0 * 1024 * 1024)).register(prometheusRegistry);
    }

    public static void main(String[] args) throws InterruptedException {
        final ServerTest serverTest = new ServerTest();
        serverTest.registerCustomPrometheusMetrics(serverTest.server.getPrometheusRegistry());
        serverTest.server.start();

        //while(true) {
           // System.out.println("Connected clients: %d".formatted(serverTest.getServer().getClientHolder().getData().size()));
            //Thread.sleep(1000);
            //System.out.println(receivedTestPackets.get());
        //}
    }

    @Subscribe
    public void onTest(TestPacket testPacket) {
        receivedTestPackets.incrementAndGet();

        //System.out.println(Thread.currentThread() + " " + testPacket.getData());

        if (receivedTestPackets.intValue() >= PACKETS_TO_RECEIVE) {
            server.getClientHolder().getData(testPacket.getClientUniqueId()).ifPresent(client -> client.sendPacket(new TestPacket("")));
        }
        /*if(!testPacket.isCallback()) return;
        server.getClientHolder().getData(testPacket.getClientUniqueId()).ifPresent(client -> {
            client.sendPacket(testPacket);
        });*/
    }
}
