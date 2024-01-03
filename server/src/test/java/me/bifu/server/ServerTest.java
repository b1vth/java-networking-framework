package me.bifu.server;

import lombok.Getter;
import me.bifu.common.packet.impl.TestPacket;
import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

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
                //.addClientVerificationHandler()
                // TODO: Jezeli nie chce zeby verification handler byl wymagany przy enkrypcji musze dodac boolean kolejny... do creation handlera, ktory wywoluje odpowiedni event po stworzeniu klienta...

                .addCallbackHandler()
                .addEventHandler(true)
                .encryptionEnabled(true)
                .build();
    }

    public static void main(String[] args) throws InterruptedException {
        final ServerTest serverTest = new ServerTest();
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
