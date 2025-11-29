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
public class ApiCallRequest {
    
    private String url;
    private String method;
    private Map<String, String> headers;
    private Map<String, String> queryParams;
    private Object body;
    private Integer maxRetries;
}
