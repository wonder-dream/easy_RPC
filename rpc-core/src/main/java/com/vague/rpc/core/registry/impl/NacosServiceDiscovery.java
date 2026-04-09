package com.vague.rpc.core.registry.impl;

import com.alibaba.nacos.api.NacosFactory;
import com.alibaba.nacos.api.exception.NacosException;
import com.alibaba.nacos.api.naming.NamingService;
import com.alibaba.nacos.api.naming.pojo.Instance;
import com.vague.rpc.core.registry.ServiceDiscovery;
import lombok.extern.slf4j.Slf4j;

import java.net.InetSocketAddress;

@Slf4j
public class NacosServiceDiscovery implements ServiceDiscovery {
    private final NamingService namingService;

    public NacosServiceDiscovery(String nacosAddr) throws NacosException {
        this.namingService = NacosFactory.createNamingService(nacosAddr);
    }

    @Override
    public InetSocketAddress lookup(String serviceName) {
        try {
            Instance instance = namingService.selectOneHealthyInstance(serviceName);
            log.info("发现服务：{} -> {}:{}", serviceName, instance.getIp(), instance.getPort());
            return new InetSocketAddress(instance.getIp(), instance.getPort());
        } catch (NacosException e) {
            throw new RuntimeException("服务发现失败", e);
        }
    }
}
