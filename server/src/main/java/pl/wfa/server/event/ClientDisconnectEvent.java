package pl.wfa.server.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import pl.wfa.server.client.ConnectedClient;

@RequiredArgsConstructor
@Getter
public class ClientDisconnectEvent {

    private final ConnectedClient connectedClient;
}
