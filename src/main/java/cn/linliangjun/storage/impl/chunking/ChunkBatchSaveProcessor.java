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

import cn.linliangjun.storage.core.DataDescriptor;
import cn.linliangjun.storage.util.Batch;
import cn.linliangjun.storage.util.BatchCommitStrategy;
import cn.linliangjun.storage.util.BatchProcessor;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.io.IOException;

/**
 * 分块批量保存处理器
 *
 * @author linliangjun
 * @since 2025/11/13
 */
public class ChunkBatchSaveProcessor extends BatchProcessor<Chunk, IOException> {

    private DataDescriptor dataDescriptor;

    public ChunkBatchSaveProcessor(@NonNull BatchCommitStrategy<Chunk> batchCommitStrategy) {
        super(batchCommitStrategy);
    }

    @Nullable
    public DataDescriptor dataDescriptor() {
        return dataDescriptor;
    }

    @Override
    protected void doBatch(@SuppressWarnings("NullableProblems") @NonNull Batch<@NonNull Chunk> batch) {

    }

    @Override
    public void afterAllBatch() {
    }
}
