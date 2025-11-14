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

package cn.linliangjun.storage.core;

import org.jspecify.annotations.NonNull;

import java.time.Instant;

/**
 * 数据描述符
 *
 * @author linliangjun
 * @since 2025/11/13
 */
public final class DataDescriptor {

    /**
     * 描述符 ID
     */
    private final long id;

    /**
     * 数据大小（字节）
     */
    private final long size;

    /**
     * 数据哈希值（SHA-265）
     */
    private final byte @NonNull [] hash;

    /**
     * 创建时间
     */
    private final @NonNull Instant createAt;

    public DataDescriptor(long id, long size, byte @NonNull [] hash, @NonNull Instant createAt) {
        this.id = id;
        this.size = size;
        this.hash = hash;
        this.createAt = createAt;
    }

    public long id() {
        return id;
    }

    public long size() {
        return size;
    }

    public byte @NonNull [] hash() {
        return hash;
    }

    public @NonNull Instant createAt() {
        return createAt;
    }
}
