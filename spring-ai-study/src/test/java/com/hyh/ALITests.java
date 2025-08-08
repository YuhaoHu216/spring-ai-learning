package com.hyh;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.dashscope.image.DashScopeImageModel;
import com.alibaba.cloud.ai.dashscope.image.DashScopeImageOptions;
import org.junit.jupiter.api.Test;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;

import java.io.InputStream;

@SpringBootTest
public class ALITests {

    @Autowired
    DashScopeChatModel dashScopeChatModel;

    // call方法使用
    @Test
    void testQwen(){
        String content = dashScopeChatModel.call("你是谁");
        System.out.println(content);
    }

    // 文生图
    @Test
    void testTextToImage(@Autowired DashScopeImageModel imageModel){
        DashScopeImageOptions imageOptions = DashScopeImageOptions.builder()
                .withModel("wanx2.1-t2i-turbo").build();

        ImageResponse imageResponse = imageModel.call(
                new ImagePrompt("画一个二次元女主", imageOptions));
        String url = imageResponse.getResult().getOutput().getUrl();
        System.out.println( url);

        // 图片base64
        // imageResponse.getResult().getOutput().getB64Json();


        //按文件流相应
//        InputStream in = url.openStream();
//
//        response.setHeader("Content-Type", MediaType.IMAGE_PNG_VALUE);
//        response.getOutputStream().write(in.readAllBytes());
//        response.getOutputStream().flush();
    }
}
