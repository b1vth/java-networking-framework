package me.bifu.server.netty.handler.http;

import io.micrometer.prometheus.PrometheusMeterRegistry;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.*;
import io.prometheus.client.exporter.common.TextFormat;
import lombok.RequiredArgsConstructor;
import me.bifu.common.netty.handler.CloneableHandler;

@RequiredArgsConstructor
public class PrometheusHandler extends SimpleChannelInboundHandler<FullHttpRequest> implements CloneableHandler {

    private final PrometheusMeterRegistry prometheusRegistry;

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, FullHttpRequest request) {
        if (request.uri().equals("/metrics")) {
            String responseContent = prometheusRegistry.scrape();

            DefaultFullHttpResponse response = new DefaultFullHttpResponse(
                    HttpVersion.HTTP_1_1, HttpResponseStatus.OK, Unpooled.wrappedBuffer(responseContent.getBytes())
            );
            response.headers().set(HttpHeaderNames.CONTENT_TYPE, TextFormat.CONTENT_TYPE_004);
            response.headers().set(HttpHeaderNames.CONTENT_LENGTH, response.content().readableBytes());

            ctx.writeAndFlush(response);
        }
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        cause.printStackTrace();
        ctx.close();
    }

    @Override
    public CloneableHandler copy() {
        return new PrometheusHandler(prometheusRegistry);
    }

    @Override
    public int getPriority() {
        return 10;
    }
}
