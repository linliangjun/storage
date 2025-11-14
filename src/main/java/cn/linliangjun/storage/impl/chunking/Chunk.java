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

package cn.linliangjun.storage.impl.chunking;

import cn.linliangjun.storage.util.MessageDigestUtils;
import io.netty.buffer.ByteBuf;
import org.jspecify.annotations.NonNull;

/**
 * 块
 *
 * @author linliangjun
 * @since 2025/11/13
 */
public final class Chunk {

    /**
     * 块索引
     */
    private final long index;

    /**
     * 块数据
     */
    @NonNull
    private final ByteBuf data;

    /**
     * 块的 SHA-265 哈希值
     */
    private final byte @NonNull [] hash;

    public Chunk(long index, @NonNull ByteBuf data) {
        this.index = index;
        this.data = data;
        this.hash = MessageDigestUtils.sha256(data);
    }

    public long index() {
        return index;
    }

    public @NonNull ByteBuf data() {
        return data;
    }

    public byte @NonNull [] hash() {
        return hash;
    }
}
