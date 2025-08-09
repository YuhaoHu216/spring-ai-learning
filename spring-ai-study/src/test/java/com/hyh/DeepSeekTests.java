package com.hyh;


import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.deepseek.DeepSeekAssistantMessage;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.deepseek.DeepSeekChatOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.core.publisher.Flux;

import java.util.Arrays;

@SpringBootTest
class DeepSeekTests {

   @Autowired
   DeepSeekChatModel deepSeekChatModel;


   // 测试call方法
   @Test
   void testCall(){
        String call1 =deepSeekChatModel.call("我是张三");
        System.out.println(call1);
        String call2 =deepSeekChatModel.call("我是谁");
        System.out.println(call2);
    }

    // 流式对话
    @Test
    void testStream(){
       Flux<String> stream = deepSeekChatModel.stream("你是谁");
       stream.toIterable().forEach(System.out::print);
    }

    // options配置选项
    @Test
    void testOptions(){
        DeepSeekChatOptions options = DeepSeekChatOptions.builder()
                .temperature(0.5)
                .maxTokens(128)
                .stop(Arrays.asList("，"))
                .model("deepseek-chat")
                .build();
        Prompt prompt = new Prompt("写一首描述夏天的诗",options);
        ChatResponse res = deepSeekChatModel.call(prompt);
        System.out.println(res.getResult().getOutput().getText());
    }

    @Test
    public void deepSeekReasonerExample(@Autowired DeepSeekChatModel deepSeekChatModel) {
        DeepSeekChatOptions options = DeepSeekChatOptions.builder()
                .model("deepseek-reasoner").build();


        Prompt prompt = new Prompt("请写一句诗描述清晨。", options);
        ChatResponse res = deepSeekChatModel.call(prompt);

        DeepSeekAssistantMessage assistantMessage =  (DeepSeekAssistantMessage)res.getResult().getOutput();

        String reasoningContent = assistantMessage.getReasoningContent();
        String content = assistantMessage.getText();

        System.out.println(reasoningContent);
        System.out.println("--------------------------------------------");
        System.out.println(content);


    }


    @Test
    public void deepSeekReasonerStreamExample(@Autowired DeepSeekChatModel deepSeekChatModel) {
        DeepSeekChatOptions options = DeepSeekChatOptions.builder()
                .model("deepseek-reasoner").build();


        Prompt prompt = new Prompt("请写一句诗描述清晨。", options);
        Flux<ChatResponse> stream = deepSeekChatModel.stream(prompt);

        stream.toIterable().forEach(res -> {
            DeepSeekAssistantMessage assistantMessage =  (DeepSeekAssistantMessage)res.getResult().getOutput();
            String reasoningContent = assistantMessage.getReasoningContent();
            System.out.print(reasoningContent);
        });
        System.out.println("--------------------------------------------");
        stream.toIterable().forEach(res -> {
            DeepSeekAssistantMessage assistantMessage =  (DeepSeekAssistantMessage)res.getResult().getOutput();
            String content = assistantMessage.getText();
            System.out.print(content);
        });

    }

}
