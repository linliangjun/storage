/*
 * Copyright 2025-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.linliangjun.storage.util;

import io.netty.buffer.ByteBuf;
import jakarta.annotation.Nonnull;
import org.apache.commons.codec.digest.DigestUtils;

/**
 * 消息摘要工具类
 *
 * @author linliangjun
 * @since 2025/11/14
 */
public final class MessageDigestUtils {

    private MessageDigestUtils() {
    }

    /**
     * 计算 SHA-256 摘要
     *
     * @param buf 待计算数据
     * @return SHA-256 摘要
     */
    public static byte[] sha256(@Nonnull ByteBuf buf) {
        byte[] array;
        if (buf.hasArray()) {
            array = buf.array();
        } else {
            array = new byte[buf.readableBytes()];
            buf.getBytes(buf.readerIndex(), array);
        }
        return DigestUtils.sha256(array);
    }
}
