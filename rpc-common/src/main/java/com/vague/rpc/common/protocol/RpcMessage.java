package com.vague.rpc.common.protocol;

import lombok.Data;

@Data
public class RpcMessage {
    public static final short MAGIC = 0x5643;    // 魔数
    public static final byte VERSION = 1;        // 协议版本
    public static final byte TYPE_REQUEST = 1;   // 请求类型
    public static final byte TYPE_RESPONSE = 2;  // 响应类型
    public static final byte TYPE_HEARTBEAT = 3; // 心跳类型

    private byte type;    // 类型
    private Object body;  // 请求或者响应
}
