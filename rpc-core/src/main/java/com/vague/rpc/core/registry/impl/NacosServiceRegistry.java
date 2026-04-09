package com.vague.rpc.core.registry.impl;

import com.alibaba.nacos.api.exception.NacosException;
import com.alibaba.nacos.api.naming.NamingFactory;
import com.alibaba.nacos.api.naming.NamingService;
import com.vague.rpc.core.registry.ServiceRegistry;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class NacosServiceRegistry implements ServiceRegistry {
    private final NamingService namingService;
    private final String host;
    private final int port;

    public NacosServiceRegistry(String nacosAddr, String host, int port) throws NacosException {
        this.namingService = NamingFactory.createNamingService(nacosAddr);
        this.host = host;
        this.port = port;
    }

    @Override
    public void register(String serviceName, Object instance) {
        try {
            namingService.registerInstance(serviceName, host, port);
            log.info("服务注册成功：{} -> {}:{}", serviceName, host, port);
        } catch (NacosException e) {
            throw new RuntimeException("服务注册失败", e);
        }
    }

    @Override
    public Object get(String serviceName) {
        throw  new UnsupportedOperationException("Nacos 注册表不支持本地查找");
    }
}
