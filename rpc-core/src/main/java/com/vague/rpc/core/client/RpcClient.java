package com.vague.rpc.core.client;

import com.vague.rpc.common.protocol.RpcMessage;
import com.vague.rpc.common.protocol.RpcRequest;
import com.vague.rpc.common.protocol.RpcResponse;
import com.vague.rpc.core.registry.ServiceDiscovery;
import io.netty.channel.Channel;

import java.net.InetSocketAddress;
import java.util.concurrent.CompletableFuture;

public class RpcClient {
    private final ConnectionPool connectionPool;
    private final ServiceDiscovery discovery;

    public RpcClient(ConnectionPool connectionPool, ServiceDiscovery discovery) {
        this.connectionPool = connectionPool;
        this.discovery = discovery;
    }

    public RpcResponse sendRequest(RpcRequest request, String serviceName) throws Exception {
        InetSocketAddress address = discovery.lookup(serviceName);
        Channel channel =  connectionPool.getConnection(address);
        try {
            CompletableFuture<RpcResponse> future = new  CompletableFuture<>();
            PendingRequests.put(request.getRequestId(), future);

            RpcMessage msg = new RpcMessage();
            msg.setType(RpcMessage.TYPE_REQUEST);
            msg.setBody(request);
            channel.writeAndFlush(msg);

            return future.get();
        } finally {
            connectionPool.releaseConnection(channel);
        }
    }
}
