package com.vague.rpc.core.codec;

import com.vague.rpc.common.protocol.RpcMessage;
import com.vague.rpc.common.protocol.RpcRequest;
import com.vague.rpc.common.protocol.RpcResponse;
import com.vague.rpc.core.serialization.KryoSerializer;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;

public class RpcDecoder extends LengthFieldBasedFrameDecoder {
    private final KryoSerializer serializer = new KryoSerializer();

    public RpcDecoder() {
        super(8 * 1024 * 1024, 4, 4, 0, 0);
    }

    @Override
    protected Object decode(ChannelHandlerContext ctx, ByteBuf in) throws Exception {
        ByteBuf frame = (ByteBuf) super.decode(ctx, in);
        if (frame == null) {
            return null;
        }

        try {
            short magic = frame.readShort();    // 读取魔数
            if (magic != RpcMessage.MAGIC) {
                throw new Exception("非法魔数字" + magic);
            }
            frame.readByte();               // 读取版本号
            byte type = frame.readByte();   // 请求类型
            int length = frame.readInt();   // 数据长度（最大8M）

            byte[] body = new byte[length]; // 接受数据
            frame.readBytes(body);

            if (type == RpcMessage.TYPE_HEARTBEAT) {     // 遇到心跳包
                frame.skipBytes(length);     // 跳过 body
                RpcMessage msg = new RpcMessage();
                msg.setType(type);
                return msg;
            }
            Class<?> clazz = (type == RpcMessage.TYPE_REQUEST) ? RpcRequest.class : RpcResponse.class;
            Object obj = serializer.deserialize(body, clazz);

            RpcMessage msg = new RpcMessage();
            msg.setBody(obj);
            msg.setType(type);
            return msg;
        } finally {
            frame.release();
        }
    }
}
