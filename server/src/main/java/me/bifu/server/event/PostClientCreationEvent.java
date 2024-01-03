package me.bifu.server.event;

import lombok.*;
import me.bifu.common.connection.Connection;

@Builder
@AllArgsConstructor
@Getter
@EqualsAndHashCode
@ToString
public final class PostClientCreationEvent {
    private final Connection connection;
}
