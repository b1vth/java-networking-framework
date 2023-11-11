package me.bifu.server.event;

import lombok.Builder;
import me.bifu.common.connection.Connection;

@Builder
public record PostClientCreationEvent(Connection connection) {
}
