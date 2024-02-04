package pl.wfa.server.handler.tcp;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import lombok.RequiredArgsConstructor;
import org.greenrobot.eventbus.EventBus;
import pl.wfa.common.netty.handler.CloneableHandler;
import pl.wfa.common.packet.Packet;
import pl.wfa.server.client.ClientHolder;
import pl.wfa.server.client.ConnectedClient;
import pl.wfa.server.event.ClientDisconnectEvent;

import java.util.UUID;

@RequiredArgsConstructor
public class ClientDisconnectHandler extends ChannelInboundHandlerAdapter implements CloneableHandler {
    private UUID currentChannelClientUniqueId;
    private final ClientHolder clientHolder;


    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if (this.currentChannelClientUniqueId == null) {
            if (msg instanceof Packet packet) {
                this.currentChannelClientUniqueId = packet.getClientUniqueId();
            }
        }
        super.channelRead(ctx, msg);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        clientHolder.getData(currentChannelClientUniqueId).ifPresent(client -> {
            if (!EventBus.getDefault().hasSubscriberForEvent(ClientDisconnectEvent.class)) return;
            EventBus.getDefault().post(new ClientDisconnectEvent((ConnectedClient) client));
            clientHolder.removeData(currentChannelClientUniqueId);
        });
        super.channelInactive(ctx);
    }

    @Override
    public CloneableHandler copy() {
        return new ClientDisconnectHandler(clientHolder);
    }

    @Override
    public int getPriority() {
        return 20;
    }
}
