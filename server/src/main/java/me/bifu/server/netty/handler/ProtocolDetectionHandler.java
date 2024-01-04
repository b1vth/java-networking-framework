package me.bifu.server.netty.handler;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import lombok.RequiredArgsConstructor;
import me.bifu.common.netty.handler.CloneableHandler;
import me.bifu.server.netty.handler.tcp.DefaultErrorHandler;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;

@RequiredArgsConstructor
public class ProtocolDetectionHandler extends ChannelInboundHandlerAdapter implements CloneableHandler {

    private final LinkedHashMap<String, ChannelHandler> tcpHandlers;
    private final LinkedHashMap<String, ChannelHandler> httpHandlers;

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {
        if (msg instanceof ByteBuf buffer) {
            if (isHttpTraffic(buffer)) {
                if (httpHandlers != null)
                    httpHandlers.forEach((handlerName, handler) -> {
                        ctx.pipeline().addLast(handlerName, (handler instanceof CloneableHandler ? ((CloneableHandler) handler).copy() : handler));
                    });
                ctx.pipeline().forEach(stringChannelHandlerEntry -> {
                    System.out.println(stringChannelHandlerEntry.getKey());
                });
            } else {
                tcpHandlers.forEach((handlerName, handler) -> {
                    ctx.pipeline().addLast(handlerName, (handler instanceof CloneableHandler ? ((CloneableHandler) handler).copy() : handler));
                });
            }
            ctx.pipeline().remove(this);
            ctx.fireChannelRead(msg);
        } else {
            ctx.fireChannelRead(msg);
        }
    }

    private boolean isHttpTraffic(ByteBuf buffer) {
        if (buffer.readableBytes() >= 12) {
            byte[] bytes = new byte[12];
            buffer.getBytes(0, bytes);
            String data = new String(bytes, StandardCharsets.UTF_8);
            return data.contains("HTTP") || (data.contains("GET") || data.contains("POST") || data.contains("PUT") || data.contains("PATCH") || data.contains("DELETE") || data.contains("OPTIONS") || data.contains("HEAD"));
        }
        return false;
    }

    @Override
    public CloneableHandler copy() {
        return new ProtocolDetectionHandler(tcpHandlers, httpHandlers);
    }

    @Override
    public int getPriority() {
        return 0;
    }
}
