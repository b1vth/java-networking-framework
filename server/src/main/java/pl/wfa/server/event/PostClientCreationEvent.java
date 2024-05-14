package pl.wfa.server.event;

import lombok.*;
import pl.wfa.common.connection.Connection;

@Builder
@AllArgsConstructor
@Getter
@EqualsAndHashCode
@ToString
public final class PostClientCreationEvent {
    private final Connection connection;
}
