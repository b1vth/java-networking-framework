package pl.wfa.common.packet;

import org.apache.logging.log4j.Logger;
import org.objenesis.Objenesis;
import org.objenesis.ObjenesisStd;
import pl.wfa.common.logger.LogManager;
import pl.wfa.common.packet.impl.*;

import java.util.HashMap;
import java.util.Map;

public class PacketManager {

    private static final Map<Integer, Class<? extends Packet>> packetMap = new HashMap<>();
    private static final Map<Class<? extends Packet>, Integer> packetIDMap = new HashMap<>();
    private static final Map<Integer, Packet> packetCache = new HashMap<>();
    private static final Logger logger = LogManager.getLogger();
    private static final Objenesis objenesis = new ObjenesisStd();

    public static void registerPacket(Class<? extends Packet> packetClass) {
        int packetId = packetIDMap.size();
        packetIDMap.put(packetClass, packetId);
        packetMap.put(packetId, packetClass);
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
            if (!packetCache.containsKey(id)) {
                Class<? extends Packet> packetClass = packetMap.get(id);
                if (packetClass != null) {
                    Packet packetInstance = objenesis.newInstance(packetClass);
                    packetCache.put(id, packetInstance);
                } else {
                    logger.error(String.format("No packet found for id %d", id));
                }
            }
            return packetCache.get(id);
        } catch (IllegalArgumentException e) {
            logger.error(String.format("Failed to get packet with id %d: %s", id, e.getMessage()));
        }
        return null;
    }

    public static boolean containsPacketId(int id) {
        return packetIDMap.containsKey(id);
    }

    public static int getID(Class<? extends Packet> packetClass) {
        return packetIDMap.getOrDefault(packetClass, -1);
    }
}
