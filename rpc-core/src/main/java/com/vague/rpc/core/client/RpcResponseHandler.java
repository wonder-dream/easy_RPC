package com.vague.rpc.core.client;

import com.vague.rpc.common.protocol.RpcMessage;
import com.vague.rpc.common.protocol.RpcResponse;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

public class RpcResponseHandler extends SimpleChannelInboundHandler<RpcMessage> {
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, RpcMessage msg) throws Exception {
        if (msg.getType() == RpcMessage.TYPE_HEARTBEAT) {
            return;
        }
        PendingRequests.complete((RpcResponse) msg.getBody());
    }
}
