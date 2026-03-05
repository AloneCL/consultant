package com.example.cgl.consultant.rest;

import com.example.cgl.consultant.aiservice.ChatService;
import com.example.cgl.consultant.aiservice.ConsultantService;
import com.example.cgl.consultant.inout.ChatRequest;
import com.example.cgl.consultant.inout.StreamResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

import javax.validation.Valid;
import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

@RestController
public class ChatController {

    @Autowired
    private ConsultantService consultantService;

    @Autowired
    private ChatService chatService;

    @RequestMapping("/chat")
    public String chat(String message) {
        String result = consultantService.chat(message);
        return result;
    }

    @RequestMapping(value = "/streamChat", produces = "text/html;charset=utf-8")
    public Flux<String> streamChat(String message) {
        return consultantService.streamChat(message);
    }

    /**
     * SSE流式聊天接口 - 使用 SseEmitter 实现
     */
    @GetMapping(value = "/sse")
    public SseEmitter sseChat(String message) {
        SseEmitter emitter = new SseEmitter(30000L); // 30秒超时

        CompletableFuture.runAsync(() -> {
            try {
                consultantService.streamChat(message)
                        .delayElements(Duration.ofMillis(50))
                        .subscribe(
                                content -> {
                                    try {
                                        StreamResponse response = new StreamResponse();
                                        response.setContent(content);
                                        response.setFinished(false);

                                        emitter.send(SseEmitter.event()
                                                .name("message")
                                                .data(response));
                                    } catch (IOException e) {
                                        emitter.completeWithError(e);
                                    }
                                },
                                error -> {
                                    try {
                                        StreamResponse errorResponse = new StreamResponse();
                                        errorResponse.setError(error.getMessage());
                                        emitter.send(SseEmitter.event()
                                                .name("error")
                                                .data(errorResponse));
                                    } catch (IOException e) {
                                        // Ignore
                                    }
                                    emitter.completeWithError(error);
                                },
                                () -> {
                                    try {
                                        StreamResponse endResponse = new StreamResponse();
                                        endResponse.setFinished(true);

                                        emitter.send(SseEmitter.event()
                                                .name("end")
                                                .data(endResponse));
                                    } catch (IOException e) {
                                        emitter.completeWithError(e);
                                    }
                                    emitter.complete();
                                }
                        );
            } catch (Exception e) {
                emitter.completeWithError(e);
            }
        });

        // 设置超时和错误处理
        emitter.onTimeout(() -> emitter.complete());
        emitter.onError(emitter::completeWithError);

        return emitter;
    }

    /**
     * SSE流式聊天接口 - 使用 SseEmitter 接受 POST 请求
     */
    @PostMapping(value = "/sse/post")
    public SseEmitter sseChatPost(@RequestBody ChatRequest request) {
        SseEmitter emitter = new SseEmitter(30000L); // 30秒超时

        CompletableFuture.runAsync(() -> {
            try {
                chatService.streamChat(request)
                        .delayElements(Duration.ofMillis(50))
                        .subscribe(
                                chatResponse -> {
                                    try {
                                        StreamResponse streamResponse = new StreamResponse();
                                        streamResponse.setContent(chatResponse.getResult().getOutput().getText());
                                        streamResponse.setFinished(false);

                                        emitter.send(SseEmitter.event()
                                                .name("message")
                                                .data(streamResponse));
                                    } catch (IOException e) {
                                        emitter.completeWithError(e);
                                    }
                                },
                                error -> {
                                    try {
                                        StreamResponse errorResponse = new StreamResponse();
                                        errorResponse.setError(error.getMessage());
                                        emitter.send(SseEmitter.event()
                                                .name("error")
                                                .data(errorResponse));
                                    } catch (IOException e) {
                                        // Ignore
                                    }
                                    emitter.completeWithError(error);
                                },
                                () -> {
                                    try {
                                        StreamResponse endResponse = new StreamResponse();
                                        endResponse.setFinished(true);

                                        emitter.send(SseEmitter.event()
                                                .name("end")
                                                .data(endResponse));
                                    } catch (IOException e) {
                                        emitter.completeWithError(e);
                                    }
                                    emitter.complete();
                                }
                        );
            } catch (Exception e) {
                emitter.completeWithError(e);
            }
        });

        emitter.onTimeout(() -> emitter.complete());
        emitter.onError(emitter::completeWithError);

        return emitter;
    }

    /**
     * SSE流式聊天接口 - 基于Flux的实现
     */
    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<StreamResponse>> streamSseChat(@Valid @RequestBody ChatRequest request) {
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
                        .build()))
                .onErrorResume(throwable -> {
                    StreamResponse errorResponse = new StreamResponse();
                    errorResponse.setError(throwable.getMessage());
                    return Flux.just(ServerSentEvent.<StreamResponse>builder()
                            .data(errorResponse)
                            .event("error")
                            .id(String.valueOf(System.currentTimeMillis()))
                            .build());
                })
                .delayElements(Duration.ofMillis(50));
    }


}
