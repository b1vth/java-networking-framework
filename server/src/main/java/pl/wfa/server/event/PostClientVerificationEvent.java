package pl.wfa.server.event;

import io.netty.channel.Channel;
import lombok.*;
import pl.wfa.common.connection.Connection;

@Builder
@AllArgsConstructor
@Getter
@EqualsAndHashCode
@ToString
public class PostClientVerificationEvent {

    private final Connection connection;
    private final Channel channel;
}
