package com.vague.rpc.core.server;

import com.vague.rpc.core.codec.RpcDecoder;
import com.vague.rpc.core.codec.RpcEncoder;
import com.vague.rpc.core.handler.RpcRequestHandler;
import com.vague.rpc.core.registry.ServiceRegistry;
import com.vague.rpc.core.registry.impl.LocalServiceRegistry;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.timeout.IdleStateHandler;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class RpcServer {
    private final int port;
    private final ServiceRegistry registry = new LocalServiceRegistry();

    public RpcServer(int port) {
        this.port = port;
    }

    public void registryService(String serviceName, Object instance) {
        registry.register(serviceName, instance);
    }

    public void start() throws Exception {
        EventLoopGroup boss = new NioEventLoopGroup(1);
        EventLoopGroup worker = new NioEventLoopGroup();
        try {
            new ServerBootstrap()
                    .group(boss, worker)
                    .channel(NioServerSocketChannel.class)
                    .childHandler(new ChannelInitializer<SocketChannel>() {

                        @Override
                        protected void initChannel(SocketChannel socketChannel) throws Exception {
                            socketChannel.pipeline()
                                    .addLast(new IdleStateHandler(60, 0, 0))
                                    .addLast(new RpcDecoder())
                                    .addLast(new RpcEncoder())
                                    .addLast(new RpcRequestHandler(registry));
                        }
                    })
                    .bind(port)
                    .sync()
                    .channel()
                    .closeFuture()
                    .sync();
        } finally {
            boss.shutdownGracefully();
            worker.shutdownGracefully();
        }
    }
}
