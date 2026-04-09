package com.vague.rpc.demo;

import com.vague.rpc.core.client.ConnectionPool;
import com.vague.rpc.core.client.RpcClient;
import com.vague.rpc.core.proxy.RpcClientProxy;
import com.vague.rpc.core.registry.impl.NacosServiceDiscovery;

public class ConsumerMain {
    public static void main(String[] args) throws Exception {
        NacosServiceDiscovery discovery = new NacosServiceDiscovery("127.0.0.1:8848");
        RpcClient client = new RpcClient(new ConnectionPool(),  discovery);

        HelloService helloService = new RpcClientProxy(client, HelloService.class.getName())
                .getProxy(HelloService.class);

        System.out.println(helloService.hello("Vague"));
    }
}
