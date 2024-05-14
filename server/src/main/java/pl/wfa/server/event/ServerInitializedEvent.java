package pl.wfa.server.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import pl.wfa.server.IServer;

@RequiredArgsConstructor
@Getter
public class ServerInitializedEvent {

    private final IServer server;
}
