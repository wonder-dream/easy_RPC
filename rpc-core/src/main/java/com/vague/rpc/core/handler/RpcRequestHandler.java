package com.vague.rpc.core.handler;

import com.vague.rpc.common.protocol.RpcMessage;
import com.vague.rpc.common.protocol.RpcRequest;
import com.vague.rpc.common.protocol.RpcResponse;
import com.vague.rpc.core.registry.ServiceRegistry;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.lang.reflect.Method;

@Slf4j
@RequiredArgsConstructor
public class RpcRequestHandler extends SimpleChannelInboundHandler<RpcMessage> {

    private final ServiceRegistry registry;

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, RpcMessage msg) throws Exception {
        if (msg.getType() == RpcMessage.TYPE_HEARTBEAT) {    // 给心跳包返回 pong
            RpcMessage pong = new RpcMessage();
            pong.setType(RpcMessage.TYPE_HEARTBEAT);
            ctx.writeAndFlush(pong);
            return;
        }

        RpcRequest request = (RpcRequest) msg.getBody();
        RpcMessage response = new RpcMessage();
        response.setType(RpcMessage.TYPE_RESPONSE);
        response.setBody(invokeMethod(request));
        ctx.writeAndFlush(response);
    }

    private RpcResponse invokeMethod(RpcRequest request) {
        Object service = registry.get(request.getInterfaceName());
        if (service == null) {
            return RpcResponse.fail(request.getRequestId(), "服务未找到：" + request.getInterfaceName());
        }
        try {
            Method method = service.getClass().getMethod((request.getMethodName()), request.getParamTypes());
            Object result = method.invoke(service, request.getParams());
            return RpcResponse.success(request.getRequestId(), result);
        } catch (Exception e) {
            log.error("方法调用失败", e);
            return RpcResponse.fail(request.getRequestId(), e.getMessage());
        }
    }
    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (evt instanceof IdleStateEvent event && event.state() == IdleState.READER_IDLE) {
            log.warn("客户端心跳超时， 关闭连接");
            ctx.close();
        } else {
            super.userEventTriggered(ctx, evt);
        }
    }
}
