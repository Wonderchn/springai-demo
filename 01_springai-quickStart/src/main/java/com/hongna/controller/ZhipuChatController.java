package com.hongna.controller;

import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.zhipuai.ZhiPuAiChatOptions;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
@RequestMapping("/zhipu")
public class ZhipuChatController {
    
    // 注入 ChatModel（Spring AI 自动配置）
    private final ChatModel chatModel;
    
    public ZhipuChatController(ChatModel chatModel) {
        this.chatModel = chatModel;
    }
    
    @GetMapping("/simple")
    public String simpleChat(@RequestParam String query) {
        // 最简单的调用：传入字符串，返回字符串
        return chatModel.call(query);
    }


    @GetMapping("/message")
    public String message(@RequestParam(name = "query") String query) {
        SystemMessage systemMessage = new SystemMessage("你是一个有用的AI助手。");
        UserMessage userMessage = new UserMessage(query);
        // 调用模型
        return chatModel.call(systemMessage,userMessage);
    }


    @GetMapping("/chatOptions")
    public ChatResponse chatOptions(@RequestParam(name = "query") String query) {
        SystemMessage systemMessage = new SystemMessage("你是一个有用的AI助手。");
        UserMessage userMessage = new UserMessage(query);
        ZhiPuAiChatOptions zhiPuAiChatOptions = new ZhiPuAiChatOptions();
        zhiPuAiChatOptions.setModel("glm-4.5");
        zhiPuAiChatOptions.setTemperature(0.0);
        zhiPuAiChatOptions.setMaxTokens(15536);

        // 调用模型
        return chatModel.call(new Prompt(List.of(systemMessage,userMessage),zhiPuAiChatOptions));
    }


    @GetMapping("/chatResponse")
    public String chatResponse(@RequestParam(name = "query") String query) {
        SystemMessage systemMessage = new SystemMessage("你是一个有用的AI助手。");
        UserMessage userMessage = new UserMessage(query);
        ZhiPuAiChatOptions zhiPuAiChatOptions = new ZhiPuAiChatOptions();
        zhiPuAiChatOptions.setModel("glm-4.5");
        zhiPuAiChatOptions.setTemperature(0.0);
        zhiPuAiChatOptions.setMaxTokens(15536);
        ChatResponse chatResponse = chatModel.call(new Prompt(List.of(systemMessage, userMessage), zhiPuAiChatOptions));

        // 调用模型
        return chatResponse.getResult().getOutput().getText();
    }


    @GetMapping("/stream/chat")
    public Flux<String> stream(@RequestParam(name = "query") String query) {
        return chatModel.stream(query);
    }
}