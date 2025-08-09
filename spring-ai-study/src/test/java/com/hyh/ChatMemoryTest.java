package com.hyh;


import com.hyh.advisor.ReReadingAdvisor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.PromptChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class ChatMemoryTest {

    @Test
    void testChatMemory(@Autowired DeepSeekChatModel deepSeekChatModel,
                        @Autowired ChatMemory chatMemory){
        ChatClient chatClient = ChatClient.builder(deepSeekChatModel)
                .defaultAdvisors(
                        PromptChatMemoryAdvisor.builder(chatMemory).build(),
                        new SimpleLoggerAdvisor()
                )
                .build();

        String content = chatClient.prompt().user("我是张三").call().content();
        System.out.println(content);

        content = chatClient.prompt().user("我叫什么").call().content();
        System.out.println( content);
    }
}


