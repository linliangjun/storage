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

/**
 * 分块策略
 *
 * <p>定义如何将输入流分割成块的算法。策略是无状态的，所有状态信息存储在 {@link ChunkingContext} 中。</p>
 *
 * <p>不同的策略可以实现不同的分块算法，例如：</p>
 * <ul>
 *     <li>固定大小分块：按固定大小分割</li>
 *     <li>内容定义分块：根据内容特征（如 Rabin 指纹）确定分块边界</li>
 * </ul>
 *
 * <p>策略通过 {@link StrategyBasedChunker} 使用，将算法与分块器框架分离。</p>
 *
 * @param <C> 分块上下文类型
 * @author linliangjun
 * @since 2025/11/13
 */
public interface  ChunkingStrategy<C extends ChunkingContext> {

    /**
     * 获取策略名称
     *
     * <p>用于标识不同的分块策略，便于日志记录和调试。</p>
     *
     * @return 策略名称
     */
    @NonNull
    String name();

    /**
     * 从输入流中获取下一个块
     *
     * <p>从输入流的当前位置读取数据，根据策略算法确定块的边界，返回一个 {@link ByteBuf}。
     * 如果输入流已读取完毕，返回 {@code null}。</p>
     *
     * <p>实现类应该：</p>
     * <ul>
     *     <li>从输入流中读取数据，直到满足分块条件</li>
     *     <li>更新上下文的状态信息（如块计数）</li>
     *     <li>返回包含块数据的 {@link ByteBuf}，调用方负责释放</li>
     *     <li>如果输入流已读取完毕，返回 {@code null}</li>
     * </ul>
     *
     * @param inputStream 输入流，应从当前位置读取
     * @param context 分块上下文，用于记录状态信息
     * @return 下一个块的 {@link ByteBuf}，如果输入流已读取完毕则返回 {@code null}
     * @throws IOException 如果读取输入流时发生错误
     */
    @Nullable
    ByteBuf next(@NonNull InputStream inputStream, @NonNull C context) throws IOException;
}
