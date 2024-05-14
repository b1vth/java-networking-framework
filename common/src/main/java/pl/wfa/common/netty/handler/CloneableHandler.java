package pl.wfa.common.netty.handler;

import io.netty.channel.ChannelHandler;

public interface CloneableHandler extends ChannelHandler, HandlerPriority {
    CloneableHandler copy();
}
