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

import io.netty.buffer.ByteBuf;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.util.function.Supplier;

/**
 * 基于策略的分块器
 *
 * <p>通过 {@link ChunkingStrategy} 实现分块逻辑的分块器。该类将分块算法与分块器框架分离，
 * 只需实现不同的策略即可支持不同的分块算法。</p>
 *
 * <p>分块上下文的生命周期由分块器管理，在 {@link #init(InputStream)} 时创建，在 {@link #close()} 时清理。</p>
 *
 * <p><strong>线程安全：</strong>该类不是线程安全的，不应在多线程环境中共享使用。</p>
 *
 * <p><strong>资源管理：</strong>如果调用了 {@link #hasNext()} 返回 {@code true}，应继续调用 {@link #next()} 获取块，
 * 否则可能导致资源泄漏。</p>
 *
 * <p>使用方式：</p>
 * <pre>{@code
 * var strategy = new FixedSizeChunkingStrategy();
 * var chunker = new StrategyBasedChunker<>(strategy, AttributeBasedChunkingContext::new);
 * chunker.init(inputStream);
 * while (chunker.hasNext()) {
 *     var chunk = chunker.next();
 *     // 处理 chunk
 * }
 * }</pre>
 *
 * @param <C> 分块上下文类型
 * @author linliangjun
 * @since 2025/11/13
 */
public class StrategyBasedChunker<C extends ChunkingContext> extends AbstractChunker {

    /**
     * 分块策略
     */
    @NonNull
    private final ChunkingStrategy<C> chunkingStrategy;

    /**
     * 上下文创建器
     */
    @NonNull
    private final Supplier<@NonNull C> chunkingContextSupplier;

    /**
     * 分块上下文
     */
    private C chunkingContext;

    /**
     * 下一个块的缓存
     */
    @Nullable
    private ByteBuf nextBuf;

    public StrategyBasedChunker(@NonNull ChunkingStrategy<C> chunkingStrategy,
                                @NonNull Supplier<@NonNull C> chunkingContextSupplier) {
        this.chunkingStrategy = chunkingStrategy;
        this.chunkingContextSupplier = chunkingContextSupplier;
    }

    @Override
    public void doInit() {
        this.chunkingContext = chunkingContextSupplier.get();
    }

    @Override
    protected void checkInitialized() {
        super.checkInitialized();
        if (chunkingContext == null) {
            throw new IllegalStateException("ChunkingContext is not initialized.");
        }
    }

    @Override
    public boolean hasNext() throws IOException {
        checkInitialized();
        if (nextBuf == null) {
            nextBuf = chunkingStrategy.next(inputStream, chunkingContext);
        }
        return nextBuf != null;
    }

    @Override
    public @NonNull Chunk next() {
        checkInitialized();
        if (nextBuf == null) {
            throw new IllegalStateException("No more chunks available. Call hasNext() first.");
        }
        var chunk = new Chunk(chunkingContext.count(), nextBuf);
        chunkingContext.incrementCount();
        nextBuf = null;
        return chunk;
    }

    @Override
    public void close() throws Exception {
        if (chunkingContext instanceof AutoCloseable closeable) {
            closeable.close();
        }
        super.close();
    }
}
