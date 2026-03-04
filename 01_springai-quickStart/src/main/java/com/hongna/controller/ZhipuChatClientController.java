package com.hongna.controller;

import com.hongna.advisor.SGCallAdvisor1;
import com.hongna.advisor.SGCallAdvisor2;
import com.hongna.entity.Book;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.zhipuai.ZhiPuAiChatOptions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/chatclient")
public class ZhipuChatClientController {
    private final ChatClient chatClient;

    public ZhipuChatClientController(ChatModel chatModel) {
        this.chatClient = ChatClient.builder(chatModel)
                .build();
    }


    @GetMapping("/simple")
    public String simpleChat(@RequestParam(name = "query") String query) {
        ZhiPuAiChatOptions chatOptions = ZhiPuAiChatOptions.builder()
                .maxTokens(15536)
                .temperature(0.0)
                .model("glm-4.5")
                .build();
        return chatClient.prompt()
                .system("你是一个有用的AI助手。")
                .user("你好，请介绍一下自己。")
                .options(chatOptions)
                .call().content();
    }

    @GetMapping("/chatResponse")
    public ChatResponse chatResponse(@RequestParam(name = "query") String query) {
        ZhiPuAiChatOptions chatOptions = ZhiPuAiChatOptions.builder()
                .maxTokens(15536)
                .temperature(0.0)
                .model("glm-4.5")
                .build();

        return chatClient.prompt()
                .system("你是一个有用的AI助手。")
                .user(query)
                .options(chatOptions)
                .call()
                .chatResponse();
    }

    @GetMapping("/entity")
    public Book response() {
        Book book = chatClient.prompt()
                .user("给我随机生成一本书，要求书名和作者都是中文")
                .call().entity(Book.class);
        return book;
    }

    @GetMapping(value = "/stream")
    public Flux<String> stream() {
        return chatClient.prompt()
                .user("给我随机生成一本书，要求书名和作者都是中文")
                .stream().content();
    }


    @GetMapping("/advisor")
    public Book advisor() {
        Book book = chatClient.prompt()
                .system("你是一个懂书的帝王，推荐一本书")
                .user("给我随机生成一本书，要求书名和作者都是中文")
                .advisors(new SGCallAdvisor1(),new SGCallAdvisor2())
                .call().entity(Book.class);
        return book;
    }


}