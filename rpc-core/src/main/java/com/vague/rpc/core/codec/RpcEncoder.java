package com.vague.rpc.core.codec;

import com.vague.rpc.common.protocol.RpcMessage;
import com.vague.rpc.core.serialization.KryoSerializer;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;

public class RpcEncoder extends MessageToByteEncoder<RpcMessage> {
    private final KryoSerializer serializer = new KryoSerializer();

    @Override
    protected void encode(ChannelHandlerContext ctx, RpcMessage msg, ByteBuf out) throws Exception {
        byte[] body = serializer.serialize(msg.getBody());
        out.writeShort(RpcMessage.MAGIC);
        out.writeByte(RpcMessage.VERSION);
        out.writeByte(msg.getType());
        out.writeInt(body.length);
        out.writeBytes(body);
    }
}
