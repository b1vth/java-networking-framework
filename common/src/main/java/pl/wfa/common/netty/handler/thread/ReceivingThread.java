package pl.wfa.common.netty.handler.thread;

import pl.wfa.common.packet.Packet;
import org.greenrobot.eventbus.EventBus;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedDeque;

public class ReceivingThread extends Thread {

    private final Queue<Packet> packetsToHandle = new ConcurrentLinkedDeque<>();
    private boolean running = true;

    @Override
    public void run() {
        setName("ReceiverThread");
        while (running) {
            synchronized (packetsToHandle) {
                try {
                    packetsToHandle.wait();
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                //for (int i = 0; i < packetsToHandle.size(); i++) {
                while (!packetsToHandle.isEmpty()) {
                    final Packet packet = packetsToHandle.poll();
                    if (EventBus.getDefault().hasSubscriberForEvent(packet.getClass()))
                        EventBus.getDefault().post(packet);
                }
            }
        }
    }

    public void addPacketToProcess(final Packet packet) {
        packetsToHandle.add(packet);
        synchronized (packetsToHandle) {
            packetsToHandle.notifyAll();
        }
    }

    public void stopRunning() {
        this.running = false;
        this.interrupt();
    }
}
