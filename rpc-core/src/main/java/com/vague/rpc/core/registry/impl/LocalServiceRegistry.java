package com.vague.rpc.core.registry.impl;

import com.vague.rpc.core.registry.ServiceRegistry;

import java.util.concurrent.ConcurrentHashMap;

public class LocalServiceRegistry implements ServiceRegistry {
    private final ConcurrentHashMap<String, Object> serviceMap = new ConcurrentHashMap<>();
    @Override
    public void register(String serviceName, Object instance) {
        serviceMap.put(serviceName, instance);
    }

    @Override
    public Object get(String serviceName) {
        return serviceMap.get(serviceName);
    }
}
