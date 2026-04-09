package com.vague.rpc.demo;

import com.vague.rpc.core.registry.impl.NacosServiceRegistry;
import com.vague.rpc.core.server.RpcServer;

public class ProviderMain {
    public static void main(String[] args) throws Exception {
        NacosServiceRegistry nacosServiceRegistry =
                new NacosServiceRegistry("127.0.0.1:8848", "127.0.0.1", 8080);
        RpcServer rpcServer = new RpcServer(8080);
        rpcServer.registryService(HelloService.class.getName(), new HelloServiceImpl());
        nacosServiceRegistry.register(HelloService.class.getName(), null);
        System.out.println("服务端启动，端口号：8080");
        rpcServer.start();
    }
}
