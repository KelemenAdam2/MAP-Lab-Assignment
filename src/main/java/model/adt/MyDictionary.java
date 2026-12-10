package model.adt;

import exceptions.ADTException;

import java.util.HashMap;
import java.util.Map;

public class MyDictionary<K, V> implements IDictionary<K, V> {
    private final Map<K, V> dict = new HashMap<>(); // java.util

    @Override public synchronized boolean isDefined(K k) { return dict.containsKey(k); }

    @Override
    public synchronized V lookup(K k) throws ADTException {
        if (!dict.containsKey(k)) throw new ADTException("key not found");
        return dict.get(k);
    }

    @Override public synchronized void put(K k, V v) {dict.putIfAbsent(k, v);}

    @Override public synchronized void update(K k, V v) throws ADTException {
        if (!dict.containsKey(k)) throw new ADTException("key not found");
        dict.replace(k,v);
    }

    @Override public synchronized String toString() { return dict.toString(); }

    @Override public synchronized void remove(K key) throws ADTException{
        if (!dict.containsKey(key)) throw new ADTException("key not found");
        dict.remove(key);
    }

    @Override public synchronized Map<K, V> toMap(){
        return Map.copyOf(dict);
    }

    @Override public synchronized IDictionary<K, V> copy(){
        MyDictionary<K, V> copy = new MyDictionary<>();
        copy.dict.putAll(this.dict);
        return copy;
    }
}
