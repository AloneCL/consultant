package com.example.cgl.consultant.inout;

import lombok.Data;

@Data
public class StreamResponse {
    private String content;
    private Boolean finished = false;
    private String error;


}
