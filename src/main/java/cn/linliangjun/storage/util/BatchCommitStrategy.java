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

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * 批提交策略
 *
 * <p>用于决定何时触发批次提交。当 {@link #shouldCommit(Batch)} 返回 {@code true} 时，
 * {@link BatchProcessor} 会立即调用 {@link BatchProcessor#commit()} 提交当前批次。</p>
 *
 * @param <T> 元素类型
 * @author linliangjun
 * @since 2025/11/13
 */
public interface BatchCommitStrategy<T> {

    /**
     * 判断是否应该提交当前批次
     *
     * @param batch 当前批次
     * @return 如果应该提交，返回 {@code true}；否则返回 {@code false}
     */
    boolean shouldCommit(@NonNull Batch<@Nullable T> batch);
}
