package pl.wfa.server;

import com.sun.management.OperatingSystemMXBean;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.prometheus.PrometheusMeterRegistry;
import io.netty.util.internal.StringUtil;
import lombok.Getter;
import lombok.SneakyThrows;
import org.apache.logging.log4j.util.Strings;
import org.greenrobot.eventbus.ThreadMode;
import pl.wfa.common.logger.LogManager;
import pl.wfa.common.packet.impl.TestPacket;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;
import pl.wfa.server.handler.tcp.DefaultErrorHandler;

import java.lang.management.ManagementFactory;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicInteger;

public class ServerTest {

    @Getter
    private final Server server;

    static AtomicInteger receivedTestPackets = new AtomicInteger(0);

    private final static int PACKETS_TO_RECEIVE = 10000;

    public ServerTest() {
        EventBus.getDefault().register(this);

        this.server = Server.builder()
                .ip("0.0.0.0")
                .port((short) 8888)
                .bossGroupThreadCount(1)
                .workerGroupThreadCount(4)
                .addClientCreationHandler()
                //.addClientVerificationHandler()
                .addCallbackHandler()
                .addEventHandler(true)
                .prometheusEnabled(true)
                .encryptionEnabled(true)
                .build();

        /*new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(1000);
                    System.out.println(receivedTestPackets.get());
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        }).start();*/
    }

    private void registerCustomPrometheusMetrics(PrometheusMeterRegistry prometheusRegistry) {
        final OperatingSystemMXBean osBean = (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();

        Gauge.builder("system_total_memory", () -> osBean.getTotalPhysicalMemorySize() / (1024.0 * 1024 * 1024)).register(prometheusRegistry);
    }

    public static void main(String[] args) {
        final ServerTest serverTest = new ServerTest();
        serverTest.registerCustomPrometheusMetrics(serverTest.server.getPrometheusRegistry());
        serverTest.server.start();
    }

    @Subscribe/*(threadMode = ThreadMode.ASYNC)*/
    public void onTest(TestPacket testPacket) {
        receivedTestPackets.incrementAndGet();

        if (receivedTestPackets.get() >= PACKETS_TO_RECEIVE) {
            receivedTestPackets.set(0);
            server.getClientHolder().getData(testPacket.getClientUniqueId()).ifPresent(client -> client.sendPacket(new TestPacket("")));
        }
    }
}
