package me.bifu.common.holder;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class Holder<K, V> {

    private final Map<K, V> dataHolder = new HashMap<>();

    public void addData(K key, V value) {
        this.dataHolder.put(key, value);
    }

    public void removeData(K key) {
        this.dataHolder.remove(key);
    }

    public Optional<V> getData(K key) {
        return Optional.ofNullable(dataHolder.get(key));
    }

    public Map<K, V> getData() { return new HashMap<>(dataHolder); }
}
