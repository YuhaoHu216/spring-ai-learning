package com.hyh;


import com.alibaba.cloud.ai.memory.redis.RedisChatMemoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.PromptChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

@SpringBootTest
public class ChatMemoryTestS {

    // 用advisor实现记忆分隔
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

    // 配置类
    @TestConfiguration
    static class Config{

        @Bean
        ChatMemory chatMemory(ChatMemoryRepository chatMemoryRepository){
            return MessageWindowChatMemory
                    .builder()
                    .maxMessages(30)
                    .chatMemoryRepository(chatMemoryRepository).build();
        }
    }

    // 隔离ai不同用户记忆
    @Test
    void testMemorySplit(@Autowired DeepSeekChatModel deepSeekChatModel,
                         @Autowired ChatMemory chatMemory){
        ChatClient chatClient = ChatClient.builder(deepSeekChatModel)
                .defaultAdvisors(
                        PromptChatMemoryAdvisor.builder(chatMemory).build(),
                        new SimpleLoggerAdvisor()
                )
                .build();

        String content = chatClient.prompt()
                .user("我叫张三 ？")
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID,"1"))
                .call()
                .content();
        System.out.println(content);
        System.out.println("--------------------------------------------------------------------------");

        content = chatClient.prompt()
                .user("我叫什么 ？")
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID,"1"))
                .call()
                .content();
        System.out.println(content);


        System.out.println("--------------------------------------------------------------------------");

        content = chatClient.prompt()
                .user("我叫什么 ？")
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID,"2"))
                .call()
                .content();
        System.out.println(content);
    }

    /**
     * 记忆存在mysql数据
     * @param deepSeekChatModel
     * @param chatMemory
     */
    @Test
    void testMemoryDB(@Autowired DeepSeekChatModel deepSeekChatModel,
                      @Autowired ChatMemory chatMemory){
        ChatClient chatClient = ChatClient.builder(deepSeekChatModel)
                .defaultAdvisors(
                        PromptChatMemoryAdvisor.builder(chatMemory).build(),
                        new SimpleLoggerAdvisor()
                )
                .build();

        String content = chatClient.prompt()
                .user("你好，我叫李四")
                .advisors()
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID,"1"))
                .call()
                .content();
        System.out.println(content);
        System.out.println("--------------------------------------------------------------------------");

        content = chatClient.prompt()
                .user("我叫什么 ？")
                .advisors()
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID,"1"))
                .call()
                .content();
        System.out.println(content);
    }


}


