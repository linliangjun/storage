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

/**
 * 固定大小的批提交策略
 *
 * <p>当收集的元素数量达到指定大小时，触发批次提交。</p>
 *
 * @param <T> 元素类型
 * @author linliangjun
 * @since 2025/11/13
 */
public final class FixedSizeBatchCommitStrategy<T> implements BatchCommitStrategy<T> {

    private final int batchSize;

    /**
     * 创建固定大小的批提交策略
     *
     * @param batchSize 批次大小，必须大于 0
     * @throws IllegalArgumentException 如果 batchSize 小于等于 0
     */
    public FixedSizeBatchCommitStrategy(int batchSize) {
        if (batchSize <= 0) {
            throw new IllegalArgumentException("Batch size must be greater than 0, but was: " + batchSize);
        }
        this.batchSize = batchSize;
    }

    @Override
    public boolean shouldCommit(@NonNull Batch<T> batch) {
        return batch.size() >= batchSize;
    }
}
