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

package cn.linliangjun.storage.core;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * 存储服务
 *
 * <p>提供数据的存储和读取功能。</p>
 *
 * @author linliangjun
 * @since 2025/11/13
 */
public interface StorageService {

    /**
     * 保存输入流中的数据
     *
     * <p>将输入流中的数据保存到存储后端，并返回数据描述符。</p>
     *
     * @param inputStream 要保存的输入流
     * @return 数据描述符，包含数据的元信息
     * @throws IOException 如果保存过程中发生错误
     */
    @NonNull
    DataDescriptor save(@NonNull InputStream inputStream) throws IOException;

    /**
     * 根据 ID 加载数据
     *
     * <p>从存储后端加载指定 ID 的数据，返回输入流。如果数据不存在，返回 {@code null}。</p>
     *
     * @param id 数据 ID
     * @return 数据的输入流，如果数据不存在则返回 {@code null}
     * @throws IOException 如果加载过程中发生错误
     */
    @Nullable
    InputStream load(long id) throws IOException;

    /**
     * 根据 ID 获取数据描述符
     *
     * <p>获取指定 ID 的数据描述符，包含数据的元信息。如果数据不存在，返回 {@code null}。</p>
     *
     * @param id 数据 ID
     * @return 数据描述符，如果数据不存在则返回 {@code null}
     */
    @Nullable
    DataDescriptor getDescriptor(long id);

    /**
     * 批量获取数据描述符
     *
     * <p>根据 ID 列表批量获取数据描述符。对于不存在的 ID，不会包含在返回列表中。</p>
     *
     * @param ids 数据 ID 列表
     * @return 数据描述符列表，只包含存在的数据
     */
    @NonNull
    List<@NonNull DataDescriptor> getDescriptors(@NonNull List<@NonNull Long> ids);
}
