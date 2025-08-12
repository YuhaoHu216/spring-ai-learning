package com.hyh.rag;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.dashscope.embedding.DashScopeEmbeddingModel;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Arrays;

@SpringBootTest
public class EmbeddingTest {

    @Test
    public void testEmbedding(@Autowired DashScopeEmbeddingModel embeddingModel) {

        float[] embedded = embeddingModel.embed("你好");
        System.out.println(embedded.length);
        System.out.println(Arrays.toString(embedded));

    }
}
