package pl.wfa.client.listener;

import lombok.RequiredArgsConstructor;
import org.greenrobot.eventbus.EventBus;
import pl.wfa.client.event.ConnectionStateChangeEvent;
import pl.wfa.common.connection.Connection;
import pl.wfa.common.logger.LogManager;
import pl.wfa.common.packet.impl.ConnectionStateChangePacket;
import org.greenrobot.eventbus.Subscribe;

@RequiredArgsConstructor
public class ConnectionStateChangePacketListener {

    private final Connection connection;

    @Subscribe
    public void onConnectionStateChange(final ConnectionStateChangePacket packet) {
        //LogManager.getLogger().info("Received connection state change packet {}", packet.getNewConnectionState());
        final ConnectionStateChangeEvent event = new ConnectionStateChangeEvent(connection, packet.getNewConnectionState());

        if (EventBus.getDefault().hasSubscriberForEvent(event.getClass()))
            EventBus.getDefault().post(event);
        this.connection.setConnectionState(event.getNewConnectionState());
    }
}
