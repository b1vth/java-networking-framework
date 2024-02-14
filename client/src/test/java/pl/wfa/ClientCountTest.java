package pl.wfa;

import pl.wfa.client.Client;
import pl.wfa.common.packet.impl.ClientVerificationResponsePacket;

import java.util.LinkedList;
import java.util.List;

public class ClientCountTest {

    private static final int CONNECTIONS = 60000;
    private static final List<Client> CONNECTED_CLIENTS = new LinkedList<>();

    public static void main(String[] args) {
        for(int i = 0; i< CONNECTIONS; i++) {
            final Client client = Client.builder()
                    .ip(args.length > 0 ? args[0] : "192.168.2.15")
                    .port(args.length > 1 ? Integer.parseInt(args[1]) : i % 2 == 0 ? 8889 : 8889 /*8890*/)
                    .workerGroupThreadCount(4)
                    .addCallbackHandler()
                    .addEventHandler(false)
                    .useSharedEventLoopGroup(true)
                    .build();

            client.connect().thenRun(() -> {
                client.sendPacket(new ClientVerificationResponsePacket(Client.getCLIENT_VERSION().hashCode()));
            });
            CONNECTED_CLIENTS.add(client);
        }
    }
}
