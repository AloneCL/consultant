package com.example.cgl.consultant.rest;

import com.example.cgl.consultant.aiservice.ChatService;
import com.example.cgl.consultant.aiservice.ConsultantService;
import com.example.cgl.consultant.inout.ChatRequest;
import com.example.cgl.consultant.inout.StreamResponse;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.apache.tomcat.util.http.parser.MediaTypeCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

import javax.validation.Valid;
import java.io.IOException;
import java.time.Duration;
import java.util.function.Consumer;

@RestController
public class ChatController {

    @Value("${langchain4j.open-ai.streaming-chat-model.base-url}")
    private String aiApiUrl;

    @Value("${langchain4j.open-ai.streaming-chat-model.api-key}")
    private String apiKey;

    @Autowired
    private ConsultantService consultantService;

    @Autowired
    private ChatService chatService;

//    @Autowired
//    private OpenAiChatModel openAiChatModel;
//
//    @RequestMapping("/chat")
//    public String chat(String message) {
//        String result = openAiChatModel.chat(message);
//        return result;
//    }

    @RequestMapping("/chat")
    public String chat(String message) {
        String result = consultantService.chat(message);
        return result;
    }

    @RequestMapping(value = "/steamChat",produces = "text/html;charset=utf-8")
    public Flux<String> streamChat(String message) {
        Flux<String> result = consultantService.streamChat(message);
        return result;
    }

//    @GetMapping("/stream")
//    public SseEmitter streamData() {
//        SseEmitter emitter = new SseEmitter();
//        WebClient webClient = WebClient.builder()
//                .baseUrl(aiApiUrl)
//                .defaultHeader("Authorization", "Bearer " + apiKey) // 确保API认证正确设置
//                .build();
//
//        webClient.post()
////                .uri("/data-endpoint") // 根据实际情况调整URI和参数
//                .retrieve()
//                .bodyToFlux(String.class) // 或者根据API返回的数据类型调整类型，例如JsonNode等
//                .subscribe(new Consumer<String>() { // 使用Consumer来处理流数据并发送到客户端
//                    @Override
//                    public void accept(String data) {
//                        try {
//                            emitter.send(SseEmitter.event().name("message").data(data)); // 发送数据到客户端
//                        } catch (IOException e) {
//                            emitter.completeWithError(e); // 发生错误时完成SSE连接并发送错误信息
//                        }
//                    }
//                }, new Consumer<Throwable>() { // 处理异常情况，例如网络问题或API错误等。
//                    @Override
//                    public void accept(Throwable throwable) {
//                        if (throwable instanceof WebClientResponseException) {
//                            emitter.completeWithError(throwable); // 发送错误信息到客户端并结束连接。
//                        } else {
//                            emitter.completeWithError(throwable); // 其他类型的异常也结束连接。
//                        }
//                    }
//                });
//        return emitter; // 返回SSE发射器实例。
//    }

    /**
     * SSE流式聊天接口
     */
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<StreamResponse>> streamChat(@Valid @RequestBody ChatRequest request) {
        return chatService.streamChat(request)
                .map(chatResponse -> {
                    StreamResponse streamResponse = new StreamResponse();
                    streamResponse.setContent(chatResponse.getResult().getOutput().getText());
                    streamResponse.setFinished(false);
                    return ServerSentEvent.<StreamResponse>builder()
                            .data(streamResponse)
                            .event("message")
                            .id(String.valueOf(System.currentTimeMillis()))
                            .build();
                })
                .concatWith(Flux.just(ServerSentEvent.<StreamResponse>builder()
                                .data(new StreamResponse() {{
                                    setFinished(true);
                                }})
                                .event("end")
                                .id(String.valueOf(System.currentTimeMillis()))
                                .build())
                        .onErrorResume(throwable -> {
                            StreamResponse errorResponse = new StreamResponse();
                            errorResponse.setError(throwable.getMessage());
                            return Flux.just(ServerSentEvent.<StreamResponse>builder()
                                    .data(errorResponse)
                                    .event("error")
                                    .id(String.valueOf(System.currentTimeMillis()))
                                    .build());
                        })
                        .delayElements(Duration.ofMillis(50)));
    }

}
