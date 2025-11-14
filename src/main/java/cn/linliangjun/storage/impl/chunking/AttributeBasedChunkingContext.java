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

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * 基于属性的分块上下文
 *
 * <p>实现了 {@link AutoCloseable}，在关闭时会自动清理 {@code attributes} 中实现了
 * {@link AutoCloseable} 的对象。</p>
 *
 * @author linliangjun
 * @since 2025/11/13
 */
public class AttributeBasedChunkingContext implements ChunkingContext, AutoCloseable {

    private final Map<String, Object> attributes = new HashMap<>();

    private long count;

    @Override
    public long count() {
        return count;
    }

    @Override
    public void incrementCount() {
        count++;
    }

    @NonNull
    @SuppressWarnings("unchecked")
    public <T> T getAttribute(@NonNull String key, @NonNull T defaultValue) {
        T value = (T) attributes.get(key);
        return value == null ? defaultValue : value;
    }

    public void setAttribute(@NonNull String key, @Nullable Object value) {
        attributes.put(key, value);
    }

    @Override
    public void close() throws Exception {
        Exception firstException = null;
        for (Object value : attributes.values()) {
            if (value instanceof AutoCloseable closeable) {
                try {
                    closeable.close();
                } catch (Exception e) {
                    if (firstException == null) {
                        firstException = e;
                    } else {
                        firstException.addSuppressed(e);
                    }
                }
            }
        }
        attributes.clear();
        if (firstException != null) {
            throw firstException;
        }
    }
}
