package pl.wfa.client.listener;

import lombok.RequiredArgsConstructor;
import org.greenrobot.eventbus.Subscribe;
import pl.wfa.common.connection.Connection;
import pl.wfa.common.logger.LogManager;
import pl.wfa.common.packet.impl.DisconnectPacket;

@RequiredArgsConstructor
public class DisconnectPacketListener {

    private final Connection connection;

    @Subscribe
    public void onDisconnect(final DisconnectPacket packet) {
        //LogManager.getLogger().info("Disconnected from server! {}", packet.getReason());
    }
}
