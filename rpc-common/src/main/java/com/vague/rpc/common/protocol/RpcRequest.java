package com.vague.rpc.common.protocol;

import lombok.Data;

@Data
public class RpcRequest {
    private String requestId;      // 请求 id
    private String interfaceName;  // 请求调用的接口名称
    private String methodName;     // 请求调用的方法名称
    private Class<?>[] paramTypes;  //请求的参数类型数组
    private Object[] params;       // 实际请求参数
}
