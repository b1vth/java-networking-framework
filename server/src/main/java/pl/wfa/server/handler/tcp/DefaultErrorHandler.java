package pl.wfa.server.handler.tcp;

import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import pl.wfa.common.logger.LogManager;
import pl.wfa.common.netty.handler.CloneableHandler;
import pl.wfa.common.packet.Packet;
import pl.wfa.common.util.StackTraceUtil;
import pl.wfa.server.client.ClientHolder;

import java.util.UUID;

@RequiredArgsConstructor
@Setter
@Getter
public class DefaultErrorHandler extends ChannelDuplexHandler implements CloneableHandler {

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
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        clientHolder.removeData(currentChannelClientUniqueId);
        LogManager.getLogger().error(StackTraceUtil.stackTraceToString(cause));
    }

    @Override
    public int getPriority() {
        return 50;
    }

    @Override
    public CloneableHandler copy() {
        return new DefaultErrorHandler(clientHolder);
    }
}
