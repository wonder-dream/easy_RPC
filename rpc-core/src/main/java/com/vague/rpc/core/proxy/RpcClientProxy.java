package com.vague.rpc.core.proxy;

import com.vague.rpc.common.protocol.RpcRequest;
import com.vague.rpc.common.protocol.RpcResponse;
import com.vague.rpc.core.client.RpcClient;
import lombok.RequiredArgsConstructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.UUID;

@RequiredArgsConstructor
public class RpcClientProxy implements InvocationHandler {
    private final RpcClient client;
    private final String serviceName;

    public <T> T getProxy(Class<T> clazz) {
        return (T) Proxy.newProxyInstance(clazz.getClassLoader(), new Class[]{clazz}, this);
    }
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        RpcRequest request = new RpcRequest();
        request.setRequestId(UUID.randomUUID().toString());
        request.setInterfaceName(method.getDeclaringClass().getName());
        request.setMethodName(method.getName());
        request.setParamTypes(method.getParameterTypes());
        request.setParams(args);

        RpcResponse response = client.sendRequest(request, serviceName);
        if (response.getCode() != 200) {
            throw new RuntimeException("RPC 调用失败: " + response.getErrorMsg());
        }
        return response.getData();
    }
}
