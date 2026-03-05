package com.example.cgl.consultant.aiservice;

import com.example.cgl.consultant.inout.ChatRequest;
import com.example.cgl.consultant.inout.ChatResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.time.Instant;

@Slf4j
@Service
public class ChatService {

    private final ChatModel chatModel;

    public ChatService(ChatModel chatModel) {
        this.chatModel = chatModel;
    }

    /**
     * 同步聊天方法
     */
    public ChatResponse chat(ChatRequest request) {
        Instant start = Instant.now();

        log.info("开始处理同步聊天请求, 模型: {}", request.getModel());

        try {
            org.springframework.ai.chat.model.ChatResponse response = chatModel.call(
                    new Prompt(request.getMessage())
            );

            Instant end = Instant.now();
            Duration duration = Duration.between(start, end);

            ChatResponse chatResponse = new ChatResponse();
            chatResponse.setContent(response.getResult().getOutput().getText());
            chatResponse.setModel(request.getModel());
            chatResponse.setDuration(duration.toMillis());

            log.info("同步聊天请求处理完成, 耗时: {}ms", duration.toMillis());

            return chatResponse;
        } catch (Exception e) {
            log.error("同步聊天请求处理失败: {}", e.getMessage(), e);
            throw new RuntimeException("聊天请求处理失败: " + e.getMessage(), e);
        }
    }

    /**
     * 流式聊天方法
     */
    public Flux<org.springframework.ai.chat.model.ChatResponse> streamChat(ChatRequest request) {
        Instant start = Instant.now();

        log.info("开始处理流式聊天请求, 模型: {}", request.getModel());

        return chatModel.stream(new Prompt(request.getMessage()))

                .doOnComplete(() -> {
                    Duration duration = Duration.between(start, Instant.now());
                    log.info("流式聊天请求处理完成, 耗时: {}ms", duration.toMillis());
                })
                .doOnError(error -> log.error("流式聊天请求处理失败: {}", error.getMessage(), error));
    }

}