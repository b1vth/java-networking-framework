package pl.wfa.common.holder;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class Holder<K, V> {

    private final Map<K, V> dataHolder = new ConcurrentHashMap<>();

    public void addData(K key, V value) {
        this.dataHolder.put(key, value);
    }

    public void removeData(K key) {
        this.dataHolder.remove(key);
    }

    public Optional<V> getData(K key) {
        return Optional.ofNullable(dataHolder.get(key));
    }

    public Map<K, V> getData() { return new ConcurrentHashMap<>(dataHolder); }
}
