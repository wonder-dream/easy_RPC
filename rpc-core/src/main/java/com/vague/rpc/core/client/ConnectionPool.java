package com.vague.rpc.core.client;

import com.vague.rpc.core.codec.RpcDecoder;
import com.vague.rpc.core.codec.RpcEncoder;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.timeout.IdleStateHandler;

import java.net.InetSocketAddress;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class ConnectionPool {
    // 连接获取重试次数（防止饥饿）
    private static final int MAX_RETRY = 3;

    // 预热标记，防止重复预热
    final AtomicInteger warmupCount = new AtomicInteger(0);

    private final int coreSize = 2;   // 核心核心数
    private final int maxSize = 10;   // 最大连接数
    private final EventLoopGroup eventLoopGroup;

    private final ConcurrentHashMap<InetSocketAddress, AddressPool> addresses = new ConcurrentHashMap();
    static class AddressPool {
        BlockingQueue<Channel> pool;
        AtomicInteger totalCount;

        AddressPool() {
            this.pool = new LinkedBlockingQueue<>();
            this.totalCount = new AtomicInteger(0);
        }
    }

    public ConnectionPool() {
        this.eventLoopGroup = new NioEventLoopGroup();
    }

    private Channel createChannel(InetSocketAddress address) throws Exception {
        Channel channel = new Bootstrap()
                .group(eventLoopGroup)
                .channel(NioSocketChannel.class)
                .handler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    public void initChannel(SocketChannel ch) {
                        ch.pipeline()
                                .addLast(new IdleStateHandler(30, 0, 0))
                                .addLast(new HeartbeatHandler())
                                .addLast(new RpcDecoder())
                                .addLast(new RpcEncoder())
                                .addLast(new RpcResponseHandler());
                    }
                })
                .connect(address)
                .sync()
                .channel();

        // 确保连接真正建立（Netty 的 sync() 后 channel 可能还未完全就绪）
        if (!channel.isActive()) {
            channel.close();
            throw new RuntimeException("连接创建但并不存活");
        }
        return channel;
    }

    public Channel getConnection(InetSocketAddress address) throws Exception {
        // 1.创建或者获取 AddressPool
        AddressPool pool = addresses.computeIfAbsent(address, k -> new AddressPool());

        // 2.尝试从队列拿到下一个存活连接
        Channel channel = pool.pool.poll();
        while (channel != null) {
            if (channel.isActive()) {
                return channel;
            }

            // 连接断开，丢弃并重新计数
            channel.close();
            pool.totalCount.decrementAndGet();
            channel = pool.pool.poll();
        }

        // 队列空了，尝试新建连接
        int current;
        do {
            current = pool.totalCount.get();
            if (current >= maxSize) {
                // 直接去阻塞等待
                break;
            }
        } while (!pool.totalCount.compareAndSet(current, current + 1));
        // CAS 成功表示抢到了名额，新建立连接
        if (current < maxSize) {
            try {
                return createChannel(address);
            } catch (Exception e) {
                pool.totalCount.decrementAndGet();
                throw e;
            }
        }
        // 创建失败或连接池满，阻塞等待
        Channel waited = pool.pool.poll(3, TimeUnit.SECONDS);
        if (waited == null) {
            throw new RuntimeException("连接池获取连接超时");
        }
        if (!waited.isActive()) {
            waited.close();
            pool.totalCount.decrementAndGet();
            throw new RuntimeException("获取到的连接已断开，请重试");
        }
        return waited;
    }

    public void releaseConnection(Channel channel) {
        // 1.获取地址
        InetSocketAddress address = channel.remoteAddress() != null ?
                (InetSocketAddress) channel.remoteAddress() : null;

        // 2.找到对应池
        AddressPool pool = addresses.get(address);
        if (pool == null) {
            // 2.1池子不存在，关闭连接
            channel.close();
            return;
        }

        // 3.检查连接是否存活
        if (!channel.isActive()) {
            channel.close();
            pool.totalCount.decrementAndGet();
        } else {
            pool.pool.offer(channel);
        }

    }
}
