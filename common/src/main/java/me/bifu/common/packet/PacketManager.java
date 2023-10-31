package me.bifu.common.packet;

import me.bifu.common.logger.LogManager;
import me.bifu.common.packet.impl.ClientVerificationRequestPacket;
import me.bifu.common.packet.impl.ClientVerificationResponsePacket;
import me.bifu.common.packet.impl.TestPacket;

import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class PacketManager {

    private static final Map<Integer, Class<? extends Packet>> packetMap = new HashMap<>();
    private static final Map<Class<? extends Packet>, Integer> packetIDMap = new HashMap<>();

    public static void registerPacket(Class<? extends Packet> packetClass) {
        packetIDMap.put(packetClass, packetIDMap.size());
        packetMap.put(packetMap.size(), packetClass);
    }

    static {
        registerPacket(ClientVerificationRequestPacket.class);
        registerPacket(ClientVerificationResponsePacket.class);
        registerPacket(TestPacket.class);
        /*registerPacket(ClientVerificationResponsePacket.class);
        registerPacket(Cl + e.getMessage()ientVerificationRequestPacket.class);
        registerPacket(TestPacket.class);
        registerPacket(CacheObjectRequestPacket.class);
        registerPacket(CacheRetrieveObjectRequestPacket.class);
        registerPacket(CacheRetrieveObjectResponsePacket.class);*/
    }

    public static Packet getPacket(int id) {
        try {
            return packetMap.get(id).getDeclaredConstructor().newInstance();
        } catch(InstantiationException | IllegalAccessException | IllegalArgumentException | InvocationTargetException | NoSuchMethodException | SecurityException e) {
            LogManager.getLogger().error("Failed to get packet with id {%d}: %s".formatted(id, e.getMessage()));
        }
        return null;
    }

    public static int getID(Class<? extends Packet> packetClass) {
        return packetIDMap.get(packetClass);
    }
}
