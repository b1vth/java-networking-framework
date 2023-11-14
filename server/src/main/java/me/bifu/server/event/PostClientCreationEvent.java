package me.bifu.server.event;

import lombok.Builder;
import me.bifu.common.connection.Connection;

import java.util.Objects;

@Builder
public final class PostClientCreationEvent {
    private final Connection connection;

    public PostClientCreationEvent(Connection connection) {
        this.connection = connection;
    }

    public Connection connection() {
        return connection;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (PostClientCreationEvent) obj;
        return Objects.equals(this.connection, that.connection);
    }

    @Override
    public int hashCode() {
        return Objects.hash(connection);
    }

    @Override
    public String toString() {
        return "PostClientCreationEvent[" +
                "connection=" + connection + ']';
    }

}
