package pl.wfa.server.handler;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.http.HttpMethod;
import lombok.RequiredArgsConstructor;
import pl.wfa.common.logger.LogManager;
import pl.wfa.common.netty.handler.CloneableHandler;
import pl.wfa.common.packet.Packet;
import pl.wfa.common.packet.PacketManager;
import pl.wfa.server.client.ClientHolder;
import pl.wfa.server.handler.tcp.DefaultErrorHandler;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedHashMap;

@RequiredArgsConstructor
public class ProtocolDetectionHandler extends ChannelInboundHandlerAdapter implements CloneableHandler {

    private final ClientHolder clientHolder;
    private final boolean defaultErrorHandlerEnabled;
    private final LinkedHashMap<String, ChannelHandler> tcpHandlers;
    private final LinkedHashMap<String, ChannelHandler> httpHandlers;

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {
        if (msg instanceof ByteBuf buffer) {
            if (isHttpTraffic(buffer)) {
                if (httpHandlers != null)
                    synchronized (httpHandlers) {
                        httpHandlers.forEach((handlerName, handler) -> {
                            ctx.pipeline().addLast(handlerName, (handler instanceof CloneableHandler ? ((CloneableHandler) handler).copy() : handler));
                        });
                }
            } else {
                synchronized (tcpHandlers) {
                    tcpHandlers.forEach((handlerName, handler) -> {
                        ctx.pipeline().addLast(handlerName, (handler instanceof CloneableHandler ? ((CloneableHandler) handler).copy() : handler));
                    });
                    if(this.defaultErrorHandlerEnabled) {

                    }
                }
            }
            ctx.pipeline().remove(this);
            ctx.fireChannelRead(msg);
        } else {
            ctx.fireChannelRead(msg);
        }
    }

    private static boolean isHttpTraffic(ByteBuf buffer) {
        if (buffer.readableBytes() >= 40) {
            byte[] bytes = new byte[buffer.readableBytes()];
            buffer.getBytes(0, bytes);
            String data = new String(bytes, StandardCharsets.UTF_8);
            return (data.contains("/")) && (data.contains("GET") || data.contains("POST") || data.contains("PUT") || data.contains("PATCH") || data.contains("DELETE") || data.contains("OPTIONS") || data.contains("HEAD") || data.contains("TRACE") || data.contains("CONNECT"));
        }
        return false;
    }

    @Override
    public CloneableHandler copy() {
        return new ProtocolDetectionHandler(clientHolder, defaultErrorHandlerEnabled, tcpHandlers, httpHandlers);
    }

    @Override
    public int getPriority() {
        return 0;
    }
}
