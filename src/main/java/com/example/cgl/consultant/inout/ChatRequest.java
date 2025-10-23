package com.example.cgl.consultant.inout;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class ChatRequest {

    @NotBlank(message = "消息内容不能为空")
    private String message;

    private String model = "qwen-plus";

    private Double temperature = 0.7;

    private Integer maxTokens = 2000;
}
