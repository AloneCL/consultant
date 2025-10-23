package com.example.cgl.consultant.inout;

import lombok.Data;

@Data
public class ChatResponse {
    private String content;
    private String model;
    private Long tokens;
    private Long duration;

}
