package com.example.cgl.consultant;

import com.example.cgl.consultant.aiservice.ChatService;
import com.example.cgl.consultant.inout.ChatRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class ChatServiceTest {

    @Autowired
    private ChatService chatService;

    @Test
    public void testSyncChat() {
        ChatRequest request = new ChatRequest();
        request.setMessage("请介绍一下Spring框架");
        request.setModel("qwen-plus");

        var response = chatService.chat(request);
        System.out.println("响应内容: " + response.getContent());
        System.out.println("使用模型: " + response.getModel());
        System.out.println("响应时间: " + response.getDuration() + "ms");
    }
}