package pl.wfa.server.event;

import io.netty.channel.ChannelOption;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@AllArgsConstructor
@Getter
@Setter
public class ServerPreInitializeEvent {

    private String ip;
    private int port;
    private Map<ChannelOption<?>, ?> additionalChannelOptionsMap;

}
