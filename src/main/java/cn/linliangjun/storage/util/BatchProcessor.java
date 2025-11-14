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
 * 批处理器
 *
 * <p>使用方式：</p>
 * <ul>
 *     <li>循环调用 {@link #collect(Object)} 收集元素，允许元素为 {@code null}，具体处理逻辑由子类决定。</li>
 *     <li>循环结束后必须显式调用 {@link #finish()}，该方法会提交剩余批次并执行 {@link #afterAllBatch()}。</li>
 *     <li>最后调用 {@link #close()} 释放资源；若在未完成 {@link #finish()} 的情况下关闭，将抛出异常。</li>
 * </ul>
 *
 * <p>示例：</p>
 * <pre>{@code
 * try (var processor = createBatchProcessor()) {
 *     while (source.hasNext()) {
 *         processor.collect(source.next());
 *     }
 *     processor.finish();
 * }
 * }</pre>
 * <p>其中 {@code createBatchProcessor()} 应返回具体实现，封装提交策略。</p>
 *
 * @apiNote 本类非线程安全，仅在单线程中使用。
 *
 * @author linliangjun
 * @since 2025/11/13
 */
public abstract class BatchProcessor<T, E extends Throwable> implements AutoCloseable {

    /**
     * 批次
     */
    private final Batch<T> batch = new Batch<>();

    /**
     * 批提交策略
     */
    @NonNull
    private final BatchCommitStrategy<T> batchCommitStrategy;

    protected BatchProcessor(@NonNull BatchCommitStrategy<@Nullable T> batchCommitStrategy) {
        this.batchCommitStrategy = batchCommitStrategy;
    }

    /**
     * 收集元素到批次中
     *
     * <p>将元素添加到当前批次，并根据提交策略判断是否需要提交。
     * 如果策略返回 {@code true}，会自动调用 {@link #commit()} 提交当前批次。</p>
     *
     * @param item 要收集的元素，可以为 {@code null}
     */
    public final void collect(@Nullable T item) throws E {
        batch.add(item);
        if (batchCommitStrategy.shouldCommit(batch)) {
            commit();
        }
    }

    /**
     * 完成所有批处理
     *
     * <p>提交剩余批次并执行 {@link #afterAllBatch()}。应在所有元素收集完成后调用。</p>
     */
    public final void finish() throws E {
        commit();
        afterAllBatch();
    }

    /**
     * 提交当前批次
     *
     * <p>如果批次不为空，会调用 {@link #doBatch(Batch)} 处理批次，然后清空批次。
     * 子类可以重写此方法以实现重试、事务控制等逻辑。</p>
     */
    protected void commit() throws E {
        if (batch.isNotEmpty()) {
            doBatch(batch);
            batch.incrementIndex();
            batch.clear();
        }
    }

    /**
     * 处理批次
     *
     * <p>子类必须实现此方法，定义如何处理一个批次中的元素。</p>
     *
     * @param batch 要处理的批次
     */
    protected abstract void doBatch(@NonNull Batch<@Nullable T> batch) throws E;

    /**
     * 所有批次处理完成后的回调方法。
     *
     * <p>该方法在 {@link #finish()} 中，所有批次提交完成后被调用。
     * 子类可以重写此方法以执行最终清理、结果汇总等操作。</p>
     *
     * <p>默认实现为空，子类可根据需要重写。</p>
     */
    protected void afterAllBatch() {
    }

    /**
     * 关闭批处理器并释放资源
     *
     * <p>如果还有未提交的数据，会抛出异常。应在调用 {@link #finish()} 之后调用此方法。</p>
     *
     * @throws IllegalStateException 如果还有未提交的数据
     */
    @Override
    public void close() throws Exception {
        if (batch.isNotEmpty()) {
            throw new IllegalStateException("BatchProcessor closed before pending items were committed.");
        }
        if (batchCommitStrategy instanceof AutoCloseable autoCloseable) {
            autoCloseable.close();
        }
    }
}
