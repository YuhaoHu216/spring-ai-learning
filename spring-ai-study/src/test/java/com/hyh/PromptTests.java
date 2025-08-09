package com.hyh;


import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.Resource;

@SpringBootTest
public class PromptTests {
    @Test
    public void testSystemPrompt(
            @Autowired DeepSeekChatModel chatModel, @Value("classpath:/prompt.st")Resource resource){
        ChatClient chatClient = ChatClient.builder(chatModel).defaultSystem(resource)
                .build();
        String response = chatClient.prompt()
                .system(p -> p.param("name","张三").param("age","20").param("sex","男"))
                .user("你好")
                .call().content();
        System.out.println(response);
    }
}
