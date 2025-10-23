package com.example.cgl.consultant.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpOutputMessage;
import org.springframework.http.MediaType;
import org.springframework.http.converter.AbstractHttpMessageConverter;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.converter.HttpMessageNotWritableException;
import com.example.cgl.consultant.inout.StreamResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class StreamResponseConverter
        extends AbstractHttpMessageConverter<StreamResponse> {

    private final ObjectMapper objectMapper;

    public StreamResponseConverter(ObjectMapper objectMapper) {
        // 支持 application/json 和 application/octet-stream 媒体类型
        super(MediaType.APPLICATION_JSON,
                MediaType.APPLICATION_OCTET_STREAM);
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean supports(Class<?> clazz) {
        return StreamResponse.class.isAssignableFrom(clazz);
    }

    @Override
    protected StreamResponse readInternal(Class<? extends StreamResponse> clazz,
                                          HttpInputMessage inputMessage)
            throws IOException, HttpMessageNotReadableException {
        return objectMapper.readValue(inputMessage.getBody(), StreamResponse.class);
    }

    @Override
    protected void writeInternal(StreamResponse streamResponse,
                                 HttpOutputMessage outputMessage)
            throws IOException, HttpMessageNotWritableException {
        String json = objectMapper.writeValueAsString(streamResponse);
        outputMessage.getBody().write(json.getBytes(StandardCharsets.UTF_8));
    }
}
