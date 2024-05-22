package pl.wfa.common.netty.handler.event;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import pl.wfa.common.logger.LogManager;
import pl.wfa.common.netty.handler.CloneableHandler;
import pl.wfa.common.netty.handler.thread.ReceivingThread;
import pl.wfa.common.packet.Packet;
import org.greenrobot.eventbus.EventBus;

public class EventHandler extends ChannelInboundHandlerAdapter implements CloneableHandler {

    private final boolean separateThreadRead;
    private static ReceivingThread receivingThread;

    public EventHandler(boolean separateThreadRead) {
        this.separateThreadRead = separateThreadRead;
        if (separateThreadRead && receivingThread == null) {
            receivingThread = new ReceivingThread();
            receivingThread.start();
        }
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if (msg instanceof Packet) {
            Packet packet = (Packet) msg;

            if (packet.isHandled()) {
                super.channelRead(ctx, msg);
                return;
            }

            if (separateThreadRead)
                receivingThread.addPacketToProcess(packet);
            else if (EventBus.getDefault().hasSubscriberForEvent(packet.getClass())) {
                EventBus.getDefault().post(packet);
            }
            else LogManager.getLogger().error("No subscriber for " + packet.getClass().getName());
            super.channelRead(ctx, msg);
        }
    }

    @Override
    public CloneableHandler copy() {
        return new EventHandler(separateThreadRead);
    }

    @Override
    public int getPriority() {
        return 15;
    }
}
