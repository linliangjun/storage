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

import cn.linliangjun.storage.util.TestBatchProcessor.BatchSnapshot;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * BatchProcessor 单元测试
 *
 * @author linliangjun
 * @since 2025/11/13
 */
class BatchProcessorTest {

    private TestBatchProcessor<String> processor;

    @AfterEach
    void tearDown() throws Exception {
        if (processor != null) {
            processor.close();
        }
    }

    /**
     * 测试基本的 collect 和 commit 流程
     */
    @Test
    void testBasicCollectAndCommit() {
        processor = new TestBatchProcessor<>(new FixedSizeBatchCommitStrategy<>(3));

        processor.collect("item1");
        processor.collect("item2");
        assertEquals(0, processor.processedBatches().size(), "批次不应在达到大小前提交");

        processor.collect("item3");
        assertEquals(1, processor.processedBatches().size(), "达到批次大小时应自动提交");
        assertEquals(3, processor.processedBatches().getFirst().size(), "提交的批次应包含3个元素");

        processor.finish();
    }

    /**
     * 测试 finish() 提交剩余批次
     */
    @Test
    void testFinishCommitsRemainingBatch() {
        processor = new TestBatchProcessor<>(new FixedSizeBatchCommitStrategy<>(3));

        processor.collect("item1");
        processor.collect("item2");
        assertEquals(0, processor.processedBatches().size(), "批次不应在达到大小前提交");

        processor.finish();
        assertEquals(1, processor.processedBatches().size(), "finish() 应提交剩余批次");
        assertEquals(2, processor.processedBatches().getFirst().size(), "提交的批次应包含2个元素");
        assertTrue(processor.isAfterAllBatchCalled(), "finish() 应调用 afterAllBatch()");
    }

    /**
     * 测试多个批次
     */
    @Test
    void testMultipleBatches() {
        processor = new TestBatchProcessor<>(new FixedSizeBatchCommitStrategy<>(2));

        processor.collect("item1");
        processor.collect("item2"); // 触发第一个批次
        processor.collect("item3");
        processor.collect("item4"); // 触发第二个批次
        processor.collect("item5");
        processor.finish(); // 提交第三个批次

        assertEquals(3, processor.processedBatches().size(), "应处理3个批次");
        assertEquals(2, processor.processedBatches().get(0).size(), "第一个批次应包含2个元素");
        assertEquals(2, processor.processedBatches().get(1).size(), "第二个批次应包含2个元素");
        assertEquals(1, processor.processedBatches().get(2).size(), "第三个批次应包含1个元素");
    }

    /**
     * 测试批次索引递增
     */
    @Test
    void testBatchIndexIncrement() {
        processor = new TestBatchProcessor<>(new FixedSizeBatchCommitStrategy<>(2));

        processor.collect("item1");
        processor.collect("item2"); // 批次0
        processor.collect("item3");
        processor.collect("item4"); // 批次1
        processor.collect("item5");
        processor.finish(); // 批次2

        assertEquals(3, processor.processedBatches().size(), "应处理3个批次");
        assertEquals(0, processor.processedBatches().get(0).getIndex(), "第一个批次索引应为0");
        assertEquals(1, processor.processedBatches().get(1).getIndex(), "第二个批次索引应为1");
        assertEquals(2, processor.processedBatches().get(2).getIndex(), "第三个批次索引应为2");
    }

    /**
     * 测试 null 元素处理
     */
    @Test
    void testNullElements() {
        processor = new TestBatchProcessor<>(new FixedSizeBatchCommitStrategy<>(3));

        processor.collect("item1");
        processor.collect(null);
        processor.collect("item3");

        assertEquals(1, processor.processedBatches().size(), "应提交一个批次");
        BatchSnapshot<String> batch = processor.processedBatches().getFirst();
        assertEquals(3, batch.size(), "批次应包含3个元素");

        processor.finish();
    }

    /**
     * 测试空批次处理
     */
    @Test
    void testEmptyBatch() {
        processor = new TestBatchProcessor<>(new FixedSizeBatchCommitStrategy<>(3));

        processor.finish();
        assertEquals(0, processor.processedBatches().size(), "空批次不应被提交");
    }

    /**
     * 测试 close() 在未 finish 时抛出异常
     */
    @Test
    void testCloseWithoutFinishThrowsException() {
        processor = new TestBatchProcessor<>(new FixedSizeBatchCommitStrategy<>(3));

        processor.collect("item1");
        processor.collect("item2");

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                processor::close,
                "在未 finish 的情况下 close 应抛出异常"
        );
        assertEquals(
                "BatchProcessor closed before pending items were committed.",
                exception.getMessage(),
                "异常消息应正确"
        );
        processor = null;
    }

    /**
     * 测试 close() 在 finish 后正常关闭
     */
    @Test
    void testCloseAfterFinish() {
        processor = new TestBatchProcessor<>(new FixedSizeBatchCommitStrategy<>(3));

        processor.collect("item1");
        processor.finish();
        assertDoesNotThrow(processor::close, "finish 后 close 不应抛出异常");
        processor = null;
    }

    /**
     * 测试 afterAllBatch() 回调
     */
    @Test
    void testAfterAllBatchCallback() {
        processor = new TestBatchProcessor<>(new FixedSizeBatchCommitStrategy<>(3));

        processor.collect("item1");
        assertFalse(processor.isAfterAllBatchCalled(), "finish 前 afterAllBatch 不应被调用");

        processor.finish();
        assertTrue(processor.isAfterAllBatchCalled(), "finish 后 afterAllBatch 应被调用");
    }

    /**
     * 测试自定义提交策略
     */
    @Test
    void testCustomCommitStrategy() {
        // 自定义策略：当批次包含 "commit" 时提交
        BatchCommitStrategy<String> customStrategy = batch -> {
            for (String item : batch) {
                if (StringUtils.equals(item, "commit")) {
                    return true;
                }
            }
            return false;
        };

        processor = new TestBatchProcessor<>(customStrategy);

        processor.collect("item1");
        processor.collect("item2");
        assertEquals(0, processor.processedBatches().size(), "不应提交");

        processor.collect("commit");
        assertEquals(1, processor.processedBatches().size(), "包含 'commit' 时应提交");
        assertEquals(3, processor.processedBatches().getFirst().size(), "批次应包含3个元素");

        processor.finish();
    }

    /**
     * 测试大量元素处理
     */
    @Test
    void testLargeNumberOfElements() {
        processor = new TestBatchProcessor<>(new FixedSizeBatchCommitStrategy<>(100));

        for (int i = 0; i < 250; i++) {
            processor.collect("item" + i);
        }
        processor.finish();

        assertEquals(3, processor.processedBatches().size(), "应处理3个批次");
        assertEquals(100, processor.processedBatches().get(0).size(), "第一个批次应包含100个元素");
        assertEquals(100, processor.processedBatches().get(1).size(), "第二个批次应包含100个元素");
        assertEquals(50, processor.processedBatches().get(2).size(), "第三个批次应包含50个元素");
    }
}
