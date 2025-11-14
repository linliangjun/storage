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

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * 批次
 *
 * <p>用于收集待处理的元素。允许元素为 {@code null}。</p>
 *
 * @param <T> 元素类型
 * @author linliangjun
 * @since 2025/11/13
 */
public final class Batch<T> implements Iterable<T> {

    private final List<@Nullable T> items = new ArrayList<>();

    /**
     * 批次索引（从 0 开始）
     */
    private long index = 0;

    @NonNull
    @Override
    public Iterator<T> iterator() {
        return items.iterator();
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
     * 添加元素到批次中
     *
     * @param item 要添加的元素，可以为 {@code null}
     */
    public void add(@Nullable T item) {
        items.add(item);
    }

    /**
     * 清空批次中的所有元素
     */
    public void clear() {
        items.clear();
    }

    /**
     * 判断批次是否为空
     *
     * @return 如果批次为空，返回 {@code true}；否则返回 {@code false}
     */
    public boolean isEmpty() {
        return items.isEmpty();
    }

    /**
     * 判断批次是否不为空
     *
     * @return 如果批次不为空，返回 {@code true}；否则返回 {@code false}
     */
    public boolean isNotEmpty() {
        return !items.isEmpty();
    }

    /**
     * 增加批次索引
     */
    public void incrementIndex() {
        index++;
    }

    /**
     * 获取批次索引
     *
     * @return 批次索引
     */
    public long index() {
        return index;
    }
}
