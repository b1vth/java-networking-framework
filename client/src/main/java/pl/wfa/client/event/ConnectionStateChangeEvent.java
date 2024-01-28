package pl.wfa.client.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import pl.wfa.common.connection.Connection;

@Getter
@Setter
@RequiredArgsConstructor
@AllArgsConstructor
public class ConnectionStateChangeEvent {

    private final Connection connection;
    private Connection.ConnectionState newConnectionState;
}
