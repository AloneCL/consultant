package com.example.cgl.consultant.aiservice;

import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;
import reactor.core.publisher.Flux;

@AiService(wiringMode = AiServiceWiringMode.EXPLICIT,
            chatModel = "openAiChatModel",
            streamingChatModel = "openAiStreamingChatModel")

public interface ConsultantService {

    public String chat(String message);

    public Flux<String> streamChat(String message);
}
