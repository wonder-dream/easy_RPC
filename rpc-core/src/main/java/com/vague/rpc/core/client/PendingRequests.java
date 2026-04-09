package com.vague.rpc.core.client;

import com.vague.rpc.common.protocol.RpcMessage;
import com.vague.rpc.common.protocol.RpcResponse;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

public class PendingRequests {
    private static ConcurrentHashMap<String, CompletableFuture<RpcResponse>> map = new ConcurrentHashMap<>();

    public static void put(String requestId, CompletableFuture<RpcResponse> future) {
        map.put(requestId, future);
    }

    public static void complete(RpcResponse response) {
        CompletableFuture<RpcResponse> future = map.remove(response.getRequestId());
        if (future != null) {
            future.complete(response);
        }
    }
}
