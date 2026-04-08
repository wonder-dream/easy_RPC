package com.vague.rpc.core.registry;

public interface ServiceRegistry {
    void register(String serviceName, Object instance);
    Object get(String serviceName);
}
