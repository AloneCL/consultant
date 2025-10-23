package com.example.cgl.consultant.aiservice;

import com.example.cgl.consultant.inout.ChatRequest;
import com.example.cgl.consultant.inout.ChatResponse;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.time.Instant;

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

        org.springframework.ai.chat.model.ChatResponse response = chatModel.call(
                new Prompt(request.getMessage())
        );

        Instant end = Instant.now();
        Duration duration = Duration.between(start, end);

        ChatResponse chatResponse = new ChatResponse();
        chatResponse.setContent(response.getResult().getOutput().getText());
        chatResponse.setModel(request.getModel());
        chatResponse.setDuration(duration.toMillis());

        return chatResponse;
    }

    /**
     * 流式聊天方法
     */
    public Flux<org.springframework.ai.chat.model.ChatResponse> streamChat(ChatRequest request) {
        return chatModel.stream(new Prompt(request.getMessage()));
    }

}
