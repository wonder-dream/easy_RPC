package com.vague.rpc.common.protocol;

import lombok.Data;

@Data
public class RpcResponse {
    private String requestId;    // 请求 id
    private int code;            // 状态码
    private String errorMsg;     // 错误信息
    private Object data;         // 成功时返回值
}
