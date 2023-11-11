package me.bifu.common.netty.handler;

import me.bifu.common.packet.Packet;
import org.greenrobot.eventbus.EventBus;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedDeque;

public class ReceivingThread extends Thread {


    // Is LINKED queue good idea here?
    private final Queue<Packet> packetsToHandle = new ConcurrentLinkedDeque<>();
    private boolean running = true;

    @Override
    public void run() {
        while(running) {
            try {
                packetsToHandle.wait();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            for(int i = 0; i < packetsToHandle.size(); i++) {
                final Packet packet = packetsToHandle.poll();
                if (EventBus.getDefault().isRegistered(packet.getClass()))
                    EventBus.getDefault().post(packet);
            }
        }
    }

    public void addPacketToProcess(final Packet packet) {
        packetsToHandle.add(packet);
        packet.notify();
    }

    public void stopRunning() {
        this.running = false;
    }
}
