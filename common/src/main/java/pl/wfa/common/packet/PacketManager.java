package pl.wfa.common.packet;

import pl.wfa.common.logger.LogManager;
import pl.wfa.common.packet.impl.*;

import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;

public class PacketManager {

    private static final Map<Integer, Class<? extends Packet>> packetMap = new HashMap<>();
    private static final Map<Class<? extends Packet>, Integer> packetIDMap = new HashMap<>();

    public static void registerPacket(Class<? extends Packet> packetClass) {
        packetIDMap.put(packetClass, packetIDMap.size());
        packetMap.put(packetMap.size(), packetClass);
    }

    static {
        registerPacket(PrepareTCPChannelPacket.class);
        registerPacket(ClientVerificationResponsePacket.class);
        registerPacket(EncryptionRequestPacket.class);
        registerPacket(EncryptionResponsePacket.class);
        registerPacket(ConnectionStateChangePacket.class);
        registerPacket(DisconnectPacket.class);
        registerPacket(ExamplePacket.class);
    }

    public static Packet getPacket(int id) {
        try {
            return packetMap.get(id).getDeclaredConstructor().newInstance();
        } catch(InstantiationException | IllegalAccessException | IllegalArgumentException | InvocationTargetException | NoSuchMethodException | SecurityException e) {
            LogManager.getLogger().error(String.format("Failed to get packet with id {%d}: %s", id, e.getMessage()));
        }
        return null;
    }

    public static boolean containsPacketId(int id) {
        return packetIDMap.containsKey(id);
    }

    public static int getID(Class<? extends Packet> packetClass) {
        return packetIDMap.get(packetClass);
    }
}
