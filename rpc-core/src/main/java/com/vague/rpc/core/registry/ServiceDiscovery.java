package com.vague.rpc.core.registry;

import java.net.InetSocketAddress;

public interface ServiceDiscovery {
    InetSocketAddress lookup(String serviceName);
}
