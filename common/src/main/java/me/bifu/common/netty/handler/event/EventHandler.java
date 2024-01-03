package me.bifu.common.netty.handler.event;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import me.bifu.common.netty.handler.CloneableHandler;
import me.bifu.common.netty.handler.thread.ReceivingThread;
import me.bifu.common.packet.Packet;
import org.greenrobot.eventbus.EventBus;

public class EventHandler extends ChannelInboundHandlerAdapter implements CloneableHandler {

    private final boolean separateThreadRead;
    private static ReceivingThread receivingThread;

    public EventHandler(boolean separateThreadRead) {
        this.separateThreadRead = separateThreadRead;
        if (separateThreadRead) {
            receivingThread = new ReceivingThread();
            receivingThread.start();
        }
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if (msg instanceof Packet) {
            Packet packet = (Packet) msg;
            if (separateThreadRead)
                receivingThread.addPacketToProcess(packet);
            else if (EventBus.getDefault().hasSubscriberForEvent(packet.getClass())) EventBus.getDefault().post(packet);
            else System.out.println("No subscriber for " + packet.getClass().getName());
            super.channelRead(ctx, msg);
        }
    }

    @Override
    public CloneableHandler copy() {
        return new EventHandler(separateThreadRead);
    }

    @Override
    public int getPriority() {
        return 4;
    }
}
