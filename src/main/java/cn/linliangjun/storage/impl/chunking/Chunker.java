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

import java.io.IOException;
import java.io.InputStream;

/**
 * 分块器
 *
 * <p>用于将 {@link InputStream} 转换为 {@link Chunk} 序列。一个分块器实例只对应一个输入流，
 * 处理完成后应关闭并创建新实例来处理新的输入流。</p>
 *
 * <p>使用方式：</p>
 * <pre>{@code
 * try (var chunker = createChunker()) {
 *     chunker.init(inputStream);
 *     while (chunker.hasNext()) {
 *         var chunk = chunker.next();
 *         // 处理 chunk
 *     }
 * }
 * }</pre>
 *
 * @author linliangjun
 * @since 2025/11/13
 */
public interface Chunker extends AutoCloseable {

    /**
     * 初始化分块器，设置要处理的输入流
     *
     * <p>该方法只能调用一次，应在调用 {@link #hasNext()} 或 {@link #next()} 之前调用。
     * 如果已经初始化过，实现类应抛出异常。</p>
     *
     * @param inputStream 要处理的输入流
     * @throws IllegalStateException 如果已经初始化过
     * @apiNote 分块器不负责关闭输入流，输入流的生命周期由调用方管理
     */
    void init(@NonNull InputStream inputStream);

    /**
     * 判断是否还有下一个块
     *
     * <p>应在调用 {@link #init(InputStream)} 之后调用。如果返回 {@code false}，
     * 继续调用 {@link #next()} 将抛出异常。</p>
     *
     * @return 如果还有下一个块，返回 {@code true}；否则返回 {@code false}
     * @throws IllegalStateException 如果尚未调用 {@link #init(InputStream)}
     */
    boolean hasNext() throws IOException;

    /**
     * 获取下一个块
     *
     * <p>应在调用 {@link #hasNext()} 返回 {@code true} 时调用。每次调用会返回下一个块，
     * 块的顺序与输入流中的数据顺序一致。</p>
     *
     * @return 下一个块
     * @throws IllegalStateException 如果尚未调用 {@link #init(InputStream)}，或 {@link #hasNext()} 返回 {@code false}
     */
    @NonNull
    Chunk next();

    default void close() throws Exception {
    }
}
