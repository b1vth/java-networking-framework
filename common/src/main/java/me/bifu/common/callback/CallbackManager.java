package me.bifu.common.callback;

import me.bifu.common.packet.Packet;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class CallbackManager {

    private final Map<UUID, CallbackCreator> callbacks = new LinkedHashMap<>();

    public boolean complete(Packet packet) {
        if (!callbacks.containsKey(packet.getCallbackUniqueId())) { return false; }
        callbacks.get(packet.getCallbackUniqueId()).getCompletableFuture().complete(packet);
        return true;
    }

    public void push(UUID callbackId, CallbackCreator future) {
        callbacks.put(callbackId, future);
    }

    public void removeCallback(UUID id) {
        callbacks.remove(id);
    }

    public boolean isCallback(UUID uuid) {
        return callbacks.containsKey(uuid);
    }

}
