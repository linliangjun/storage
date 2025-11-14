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
import cn.linliangjun.storage.core.StorageService;
import org.apache.commons.lang3.Validate;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.function.Supplier;

/**
 * 分块存储服务
 *
 * @author linliangjun
 * @since 2025/11/13
 */
public class ChunkingStorageService implements StorageService {

    /**
     * 分块器提供者
     */
    @NonNull
    private final Supplier<Chunker> chunkerSupplier;

    /**
     * 分块批量保存处理器提供者
     */
    @NonNull
    private final Supplier<@NonNull ChunkBatchSaveProcessor> chunkBatchSaveProcessorSupplier;

    public ChunkingStorageService(@NonNull Supplier<@NonNull Chunker> chunkerSupplier,
                                  @NonNull Supplier<@NonNull ChunkBatchSaveProcessor> chunkBatchSaveProcessorSupplier) {
        this.chunkerSupplier = chunkerSupplier;
        this.chunkBatchSaveProcessorSupplier = chunkBatchSaveProcessorSupplier;
    }

    @Override
    public @NonNull DataDescriptor save(@NonNull InputStream inputStream) throws IOException {
        try (var chunker = chunkerSupplier.get();
             var chunkBatchSaveProcessor = chunkBatchSaveProcessorSupplier.get()) {
            chunker.init(inputStream);
            while (chunker.hasNext()) {
                var chunk = chunker.next();
                chunkBatchSaveProcessor.collect(chunk);
            }
            chunkBatchSaveProcessor.finish();
            var dataDescriptor = chunkBatchSaveProcessor.dataDescriptor();
            return Validate.notNull(dataDescriptor, "DataDescriptor is null");
        } catch (RuntimeException | IOException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    @Override
    public @Nullable InputStream load(long id) {
        throw new UnsupportedOperationException("Not supported");
    }

    @Override
    public @Nullable DataDescriptor getDescriptor(long id) {
        throw new UnsupportedOperationException("Not supported");
    }

    @Override
    public @NonNull List<@NonNull DataDescriptor> getDescriptors(@NonNull List<@NonNull Long> ids) {
        throw new UnsupportedOperationException("Not supported");
    }
}
