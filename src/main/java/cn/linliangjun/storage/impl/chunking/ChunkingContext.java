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

/**
 * 分块上下文
 *
 * <p>用于在分块过程中记录状态信息，配合 {@link ChunkingStrategy} 使用。
 * 不同的分块策略可能需要不同的上下文信息，例如已处理的块数量、滑动窗口状态等。</p>
 *
 * <p>上下文通常由 {@link StrategyBasedChunker} 在初始化时创建，在关闭时清理。</p>
 *
 * @author linliangjun
 * @since 2025/11/13
 */
public interface ChunkingContext {

    /**
     * 获取已处理的块数量
     *
     * @return 已处理的块数量
     */
    long count();

    /**
     * 增加块计数
     */
    void incrementCount();
}
