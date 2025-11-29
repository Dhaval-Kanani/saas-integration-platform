package com.cloudeagle.integration.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiCallResponse {
    
    private Integer statusCode;
    private Map<String, String> headers;
    private String body;
    private Boolean success;
    private String errorMessage;
    private Long durationMs;
}
