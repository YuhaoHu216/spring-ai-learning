package com.hyh;


import org.junit.jupiter.api.Test;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import reactor.core.publisher.Flux;

@SpringBootTest
class DeepSeekTests {

   @Autowired
   DeepSeekChatModel deepSeekChatModel;


   // 测试call方法
   @Test
   void testCall(){
        String call =deepSeekChatModel.call("你是谁");
        System.out.println(call);
    }

    // 流式对话
    @Test
    void testStream(){
       Flux<String> stream = deepSeekChatModel.stream("你是谁");
       stream.toIterable().forEach(System.out::print);
    }
}
