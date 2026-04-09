package com.vague.rpc.common.protocol;

import lombok.Data;

@Data
public class RpcResponse {
    private String requestId;    // 请求 id
    private int code;            // 状态码
    private String errorMsg;     // 错误信息
    private Object data;         // 成功时返回值

    public static RpcResponse success(String requestId, Object data) {
        RpcResponse response = new RpcResponse();
        response.setRequestId(requestId);
        response.setCode(200);
        response.setData(data);
        return response;
    }

    public static RpcResponse fail(String requestId, String errorMsg) {
        RpcResponse response = new RpcResponse();
        response.setRequestId(requestId);
        response.setCode(500);
        response.setErrorMsg(errorMsg);
        return response;
    }
}
