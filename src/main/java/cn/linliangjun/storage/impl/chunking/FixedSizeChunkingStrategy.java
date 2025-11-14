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

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;

/**
 * 固定大小分块策略
 *
 * <p>将输入流按照固定大小分割成块。每个块的大小相同（除了最后一个块可能小于固定大小）。</p>
 *
 * <p>块大小可以通过上下文的属性配置，使用键 {@code "chunkSize"} 存储块大小（单位：字节）。
 * 如果未设置，将使用默认值。</p>
 *
 * <p>该策略适用于需要固定大小块的场景，例如：</p>
 * <ul>
 *     <li>网络传输：固定大小的块便于分批传输</li>
 *     <li>存储优化：固定大小的块便于存储管理</li>
 *     <li>简单场景：不需要根据内容特征分块的场景</li>
 * </ul>
 *
 * <p>使用示例：</p>
 * <pre>{@code
 * var context = new AttributeBasedChunkingContext();
 * context.setAttribute("chunkSize", 1024 * 1024); // 1MB
 * var strategy = new FixedSizeChunkingStrategy<>();
 * }</pre>
 *
 * @param <C> 分块上下文类型，必须是 {@link AttributeBasedChunkingContext} 或其子类
 * @author linliangjun
 * @since 2025/11/13
 */
public class FixedSizeChunkingStrategy<C extends AttributeBasedChunkingContext>
        extends AbstractAttributeBasedChunkingStrategy<C> {

    /**
     * 策略名称
     */
    public static final String NAME = "fixed-size";

    /**
     * 默认块大小（1MB）
     */
    private static final int DEFAULT_CHUNK_SIZE = 1024 * 1024;

    /**
     * 块大小属性键
     */
    private static final String CHUNK_SIZE_KEY = "chunkSize";

    /**
     * 创建固定大小分块策略
     */
    public FixedSizeChunkingStrategy() {
        super(NAME);
    }

    /**
     * 从输入流中获取下一个固定大小的块
     *
     * <p>从输入流的当前位置读取数据，直到达到块大小或输入流结束。如果输入流已读取完毕，返回 {@code null}。</p>
     *
     * <p>块大小从上下文的 {@code "chunkSize"} 属性中获取，如果未设置则使用默认值 {@value #DEFAULT_CHUNK_SIZE}。</p>
     *
     * @param inputStream 输入流，应从当前位置读取
     * @param context 分块上下文，用于获取块大小配置
     * @return 下一个块的 {@link ByteBuf}，如果输入流已读取完毕则返回 {@code null}
     * @throws IOException 如果读取输入流时发生错误
     */
    @Nullable
    @Override
    public ByteBuf next(@NonNull InputStream inputStream, @NonNull C context) throws IOException {
        // 获取块大小
        int chunkSize = context.getAttribute(CHUNK_SIZE_KEY, DEFAULT_CHUNK_SIZE);
        if (chunkSize <= 0) {
            throw new IllegalArgumentException("Invalid chunk size: " + chunkSize);
        }

        // 创建 ByteBuf
        ByteBuf buf = Unpooled.buffer(chunkSize, chunkSize);

        try {
            // 从输入流读取数据到 ByteBuf
            int totalRead = 0;
            byte[] buffer = new byte[Math.min(chunkSize, 8192)]; // 使用 8KB 缓冲区

            while (totalRead < chunkSize) {
                int remaining = chunkSize - totalRead;
                int toRead = Math.min(remaining, buffer.length);
                int bytesRead = inputStream.read(buffer, 0, toRead);

                if (bytesRead == -1) {
                    // 输入流已结束
                    break;
                }

                if (bytesRead > 0) {
                    buf.writeBytes(buffer, 0, bytesRead);
                    totalRead += bytesRead;
                }
            }

            // 如果没有读取到任何数据，说明输入流已结束
            if (totalRead == 0) {
                buf.release();
                return null;
            }

            return buf;
        } catch (RuntimeException | IOException e) {
            // 发生异常时释放 ByteBuf
            buf.release();
            throw e;
        }
    }
}
