# 1.SpringAI的特性

1.提示词工厂

2.对话拦截advisors

3.对话记忆

4.tools

5.RAG技术下的ETL

6.MCP(模型配置提供器)

- 在 Spring AI 中，**MCP 是一个接口（或组件）**，用来 **动态提供模型配置**，让你可以灵活切换和管理不同 AI 模型（包括本地部署的或远程 API）的参数和行为。

7.模型的评估

8.agent应用

# 2.快速入门

## 基本配置

创建好一个springboot项目后引入版本管理依赖

```xml
<dependencyManagement>
		<dependencies>
			<dependency>
				<groupId>org.springframework.ai</groupId>
				<artifactId>spring-ai-bom</artifactId>
				<version>${spring-ai.version}</version>
				<type>pom</type>
				<scope>import</scope>
			</dependency>
		</dependencies>
	</dependencyManagement>
```

然后引入对应大模型的依赖如deepseek

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
     <artifactId>spring-ai-starter-model-deepseek</artifactId>
</dependency>
```

或者openai

```xml
<dependency>
	<groupId>org.springframework.ai</groupId>
	<artifactId>spring-ai-starter-model-openai</artifactId>
</dependency>
```

引入配置(这里以deepseek为例)

```yaml
spring:
  ai:
    deepseek:
      api-key: ${DEEP_SEEK_KEY}
      chat:
        options:
          model: deepseek-chat
```

## 单元测试call方法和流式对话方法

```java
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

```

## options配置选项

temperature（温度）   

0-2  浮点数值    

**数值越高**  更有创造性   热情

数值越低  保守  

```java
@Test
public void testChatOptions() {
    DeepSeekChatOptions options = DeepSeekChatOptions.builder().temperature(1.9d).build();
    ChatResponse res = chatModel.call(new Prompt("请写一句诗描述清晨。", options));
    System.out.println(res.getResult().getOutput().getText());
}
```

也可以通过配置文件配置

```properties
spring.ai.deepseek.chat.options.temperature=0.8
```

也可通过提示词降低其主观臆想

- 只引用可靠来源中的信息，不做任何假设或扩展描述。
- 请只基于已知事实回答，不要主观臆想或添加额外内容。
- 请简明、客观地给出答案，不要进行修饰或补充未经请求的信息。

建议

| **temperature 范围** | **建议业务场景**                 | **输出风格**       | **说明/应用举例**                       |
| -------------------- | -------------------------------- | ------------------ | --------------------------------------- |
| 0.0 ~ 0.2            | 严谨问答、代码补全、数学答题     | 严格、确定、标准   | 法律/金融答题、接口返回模板、考试答卷等 |
| 0.3 ~ 0.6            | 聊天机器人、日常摘要、辅助写作   | 稍有变化、较稳妥   | 公众号摘要、普通对话、邮件生成等        |
| 0.7 ~ 1.0            | 创作内容、广告文案、标题生成     | 丰富、有创意、灵活 | 诗歌、短文案、趣味对话、产品描述等      |
| 1.1 ~ 1.5            | 脑洞风格、头脑风暴、灵感碰撞场景 | 大开脑洞、变化极强 | 故事创作、异想天开的推荐语、多样化内容  |

------

**说明：**

- 温度越低，输出越收敛和中规中矩；
- 温度越高，输出越多变、富有惊喜但有风险；
- 实战用法一般建议选 **0.5~0.8** 作为日常生产起点，需要根据业务不断测试调整。

## maxTokens

默认低 token

`maxTokens`：限制AI模型生成的最大token数（近似理解为字数上限）。

- 需要简洁回复、打分、列表、短摘要等，建议小值（如10~50）。
- 防止用户跑长对话导致无关内容或花费过多token费用。
- 如果遇到生成内容经常被截断，可以适当配置更大maxTokens。

## stop

截断你不想输出的内容  比如：

```yaml
spring:
  ai:
    deepseek:
      api-key: ${DEEP_SEEK_KEY}
      chat:
        options:
          model: deepseek-chat
          max-tokens: 20
          stop:
              - "\n"    #只想一行
              - "。"    #只想一句话
              - "政治"  #敏感词
              - "最后最总结一下"  #这种AI惯用的模板词， 减少AI词汇， 让文章更拟人
```

## 模型推理

在deepseek中，  deepseek-reasoner模型是深度思考模型

```java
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
```

也可以在配置文件中配置

```properties
spring.ai.deepseek.chat.options.model= deepseek-reasoner
```

- 当调用chatModel.call

```java
default String call(String message) {
    Prompt prompt = new Prompt(new UserMessage(message));
    Generation generation = call(prompt).getResult();
    return (generation != null) ? generation.getOutput().getText() : "";
}
```

1. - 首先会将提示词解析到Prompt对象中 （用于远程请求的messages）

- 调用deepseekModel#call---> internalCall方法

```java
public ChatResponse internalCall(Prompt prompt, ChatResponse previousChatResponse) {

    // a
    ChatCompletionRequest request = createRequest(prompt, false);

    //..省略   
    ResponseEntity<ChatCompletion> completionEntity = this.retryTemplate
    // b
    .execute(ctx -> this.deepSeekApi.chatCompletionEntity(request));

    var chatCompletion = completionEntity.getBody();
    //..省略
    ChatResponse chatResponse = new ChatResponse(generations,
                                                 from(completionEntity.getBody(), accumulatedUsage));

    observationContext.setResponse(chatResponse);

    return chatResponse;
    //.. 省略
    return response;
}
```

1. - 通过createRequest封装为远程请求所需的json对象

2. - 通过spring retry 重试机制去远程请求

```
deepseekthis.deepSeekApi.chatCompletionEntity(request)
// 通过restClient 进行远程请求
public ResponseEntity<ChatCompletion> chatCompletionEntity(ChatCompletionRequest chatRequest) {
 
		return this.restClient.post()
			.uri(this.getEndpoint(chatRequest))
			.body(chatRequest)
			.retrieve()
			.toEntity(ChatCompletion.class);
	}
```

1. - 封装响应数据