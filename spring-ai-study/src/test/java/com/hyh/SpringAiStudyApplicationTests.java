package com.hyh;

import org.junit.jupiter.api.Test;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;


@SpringBootTest
class SpringAiStudyApplicationTests {

    // call方法
    @Autowired
    DeepSeekChatModel deepSeekChatModel;

    @Test
    void testCall(){
        String call =deepSeekChatModel.call("你是谁");
        System.out.println(call);
    }

}
