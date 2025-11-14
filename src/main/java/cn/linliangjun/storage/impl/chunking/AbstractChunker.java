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

import org.jspecify.annotations.NonNull;

import java.io.InputStream;

/**
 * 抽象分块器
 *
 * <p>为 {@link Chunker} 接口提供基础实现，包括：</p>
 * <ul>
 *     <li>{@link #init(InputStream)} 方法的默认实现，包含初始化状态检查</li>
 *     <li>{@link #inputStream} 字段，子类可直接访问</li>
 *     <li>{@link #checkInitialized()} 方法，用于在 {@link #hasNext()} 和 {@link #next()} 中检查初始化状态</li>
 * </ul>
 *
 * <p>子类可以重写 {@link #doInit()} 方法以执行自定义的初始化逻辑，然后实现 {@link #hasNext()} 和 {@link #next()} 方法，
 * 并在其中调用 {@link #checkInitialized()} 进行状态检查。</p>
 *
 * @author linliangjun
 * @since 2025/11/13
 */
public abstract class AbstractChunker implements Chunker {

    /**
     * 输入流
     *
     * <p>子类可直接访问此字段。</p>
     */
    protected InputStream inputStream;

    /**
     * 初始化状态
     *
     * <p>标识分块器是否已初始化。子类可通过此字段判断初始化状态。</p>
     */
    protected boolean initialized = false;

    /**
     * 初始化分块器，设置要处理的输入流
     *
     * <p>该方法只能调用一次，如果已经初始化过，将抛出异常。</p>
     *
     * @param inputStream 要处理的输入流
     * @throws IllegalStateException 如果已经初始化过
     */
    @Override
    public final void init(@NonNull InputStream inputStream) {
        if (initialized) {
            throw new IllegalStateException("Chunker has already been initialized.");
        }
        this.inputStream = inputStream;
        doInit();
        this.initialized = true;
    }

    /**
     * 执行子类的初始化逻辑
     *
     * <p>该方法在 {@link #init(InputStream)} 中，设置输入流之后、标记为已初始化之前调用。
     * 子类可以重写此方法以执行自定义的初始化逻辑。</p>
     *
     * <p>默认实现为空，子类可根据需要重写。</p>
     */
    protected void doInit() {
    }

    /**
     * 检查是否已初始化
     *
     * @throws IllegalStateException 如果尚未初始化
     */
    protected void checkInitialized() {
        if (!initialized) {
            throw new IllegalStateException("Chunker has not been initialized. Call init() first.");
        }
    }
}
