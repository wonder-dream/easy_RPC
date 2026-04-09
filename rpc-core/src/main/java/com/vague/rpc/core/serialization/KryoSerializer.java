package com.vague.rpc.core.serialization;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import org.apache.commons.pool2.BasePooledObjectFactory;
import org.apache.commons.pool2.PooledObject;
import org.apache.commons.pool2.impl.DefaultPooledObject;
import org.apache.commons.pool2.impl.GenericObjectPool;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class KryoSerializer implements Serializer {

    private final GenericObjectPool<Kryo> pool = new GenericObjectPool<>(new BasePooledObjectFactory<>() {
        @Override
        public Kryo create() throws Exception {
            Kryo kryo = new Kryo();
            kryo.setRegistrationRequired(false);     // 关闭强制注册检查，允许 Kryo 序列化未提前注册的类
            return kryo;
        }

        @Override
        public PooledObject<Kryo> wrap(Kryo kryo) {
            return new DefaultPooledObject<>(kryo);  // 包装器将 Kryo 对象包装，便于对象池跟踪对象生命周期
        }
    });

    @Override
    public byte[] serialize(Object o) {
        try {
            Kryo kryo = pool.borrowObject();
            try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
                Output output = new Output(bos);
                kryo.writeClassAndObject(output, o);
                output.flush();
                return bos.toByteArray();
            } finally {
                pool.returnObject(kryo);
            }
        } catch (Exception e) {
            throw new RuntimeException("序列化失败", e);
        }
    }

    @Override
    public <T> T deserialize(byte[] bytes, Class<T> clazz) {
        try {
            Kryo kryo = pool.borrowObject();
            try (Input input = new Input(new ByteArrayInputStream(bytes))) {
                return clazz.cast(kryo.readClassAndObject(input));
            } finally {
                pool.returnObject(kryo);
            }
        }  catch (Exception e) {
            throw new RuntimeException("反序列化失败", e);
        }
    }
}
