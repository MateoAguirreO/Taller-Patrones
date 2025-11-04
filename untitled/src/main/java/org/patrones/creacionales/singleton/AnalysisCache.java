package org.patrones.creacionales.singleton;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


public class AnalysisCache {
    private static AnalysisCache instance;
    private final Map<String, Map<String, Object>> cache = new ConcurrentHashMap<>();

    private AnalysisCache() {}

    public static synchronized AnalysisCache getInstance() {
        if (instance == null) {
            instance = new AnalysisCache();
            System.out.println("[Singleton] AnalysisCache instance created");
        } else {
            System.out.println("[Singleton] AnalysisCache instance reused");
        }
        return instance;
    }

    public Map<String, Object> get(String key) {
        return cache.get(key);
    }

    public void put(String key, Map<String, Object> value) {
        if (key == null || value == null) return;
        cache.put(key, value);
    }

    public boolean contains(String key) {
        return cache.containsKey(key);
    }
}
