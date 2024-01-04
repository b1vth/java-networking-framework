package me.bifu.client.listener;

import lombok.RequiredArgsConstructor;
import me.bifu.common.connection.Connection;
import me.bifu.common.logger.LogManager;
import me.bifu.common.packet.impl.ConnectionStateChangePacket;
import org.greenrobot.eventbus.Subscribe;

@RequiredArgsConstructor
public class ConnectionStateChangePacketListener {

    private final Connection connection;

    @Subscribe
    public void onConnectionStateChange(final ConnectionStateChangePacket packet) {
        LogManager.getLogger().info("Received connection state change packet {}", packet.getNewConnectionState());
        this.connection.setConnectionState(packet.getNewConnectionState());
    }
}
