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

import java.util.ArrayList;
import java.util.List;

/**
 * 测试用的 BatchProcessor 实现
 *
 * <p>用于测试 {@link BatchProcessor} 的功能，暴露内部状态以便验证。</p>
 *
 * @param <T> 元素类型
 * @author linliangjun
 * @since 2025/11/13
 */
public class TestBatchProcessor<T> extends BatchProcessor<T, RuntimeException> {

    /**
     * 已处理的批次列表
     */
    private final List<BatchSnapshot<T>> processedBatches = new ArrayList<>();

    /**
     * 是否调用了 afterAllBatch
     */
    private boolean afterAllBatchCalled = false;

    /**
     * 创建测试用的 BatchProcessor
     *
     * @param strategy 批提交策略
     */
    public TestBatchProcessor(@NonNull BatchCommitStrategy<T> strategy) {
        super(strategy);
    }

    public List<BatchSnapshot<T>> processedBatches() {
        return processedBatches;
    }

    public boolean isAfterAllBatchCalled() {
        return afterAllBatchCalled;
    }

    @Override
    protected void doBatch(@NonNull Batch<T> batch) {
        processedBatches.add(new BatchSnapshot<>(batch));
    }

    @Override
    protected void afterAllBatch() {
        afterAllBatchCalled = true;
    }

    /**
     * 批次快照，用于测试时保存批次状态
     *
     * @param <T> 元素类型
     */
    public static class BatchSnapshot<T> {
        private final List<T> items;
        private final long index;

        BatchSnapshot(@NonNull Batch<T> batch) {
            this.items = new ArrayList<>();
            for (T item : batch) {
                this.items.add(item);
            }
            this.index = batch.index();
        }

        /**
         * 获取批次中的元素数量
         *
         * @return 元素数量
         */
        public int size() {
            return items.size();
        }

        /**
         * 获取批次索引
         *
         * @return 批次索引
         */
        public long getIndex() {
            return index;
        }
    }
}
