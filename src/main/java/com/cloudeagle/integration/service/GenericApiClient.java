package com.cloudeagle.integration.service;

import com.cloudeagle.integration.model.dto.ApiCallRequest;
import com.cloudeagle.integration.model.dto.ApiCallResponse;
import com.cloudeagle.integration.model.entity.ApiCallLog;
import com.cloudeagle.integration.model.entity.ApiEndpoint;
import com.cloudeagle.integration.repository.ApiCallLogRepository;
import com.cloudeagle.integration.util.JsonUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class GenericApiClient {

    private final WebClient webClient;
    private final ApiCallLogRepository apiCallLogRepository;
    private final JsonUtils jsonUtils;

    @Value("${api.client.connect-timeout}")
    private int connectTimeout;

    @Value("${api.client.read-timeout}")
    private int readTimeout;

    public GenericApiClient(WebClient.Builder webClientBuilder,
                           ApiCallLogRepository apiCallLogRepository,
                           JsonUtils jsonUtils) {
        this.webClient = webClientBuilder.build();
        this.apiCallLogRepository = apiCallLogRepository;
        this.jsonUtils = jsonUtils;
    }

    // Main method to call external APIs
    @Retryable(
        retryFor = {WebClientResponseException.class, RuntimeException.class},
        maxAttempts = 3,
        backoff = @Backoff(delay = 1000, multiplier = 2)
    )
    public ApiCallResponse callApi(ApiCallRequest request, ApiEndpoint endpoint) {
        long startTime = System.currentTimeMillis();
        
        log.info("Calling API: {} {}", request.getMethod(), request.getUrl());

        try {
            // Build request
            WebClient.RequestBodySpec requestSpec = webClient
                .method(HttpMethod.valueOf(request.getMethod()))
                .uri(uriBuilder -> {
                    uriBuilder.scheme(extractScheme(request.getUrl()))
                             .host(extractHost(request.getUrl()))
                             .path(extractPath(request.getUrl()));
                    
                    // Add query params if present
                    if (request.getQueryParams() != null) {
                        request.getQueryParams().forEach(uriBuilder::queryParam);
                    }
                    return uriBuilder.build();
                });

            // Set headers
            if (request.getHeaders() != null) {
                request.getHeaders().forEach(requestSpec::header);
            }

            // Add request body
            if (request.getBody() != null) {
                requestSpec.contentType(MediaType.APPLICATION_JSON).bodyValue(request.getBody());
            }

            // Make the call
            String responseBody = requestSpec.retrieve()
                .onStatus(HttpStatusCode::isError, response -> {
                    return response.bodyToMono(String.class)
                        .flatMap(body -> Mono.error(new RuntimeException(
                            "API call failed with status: " + response.statusCode() + ", body: " + body
                        )));
                })
                .bodyToMono(String.class)
                .timeout(Duration.ofMillis(readTimeout))
                .block();

            long duration = System.currentTimeMillis() - startTime;

            ApiCallResponse response = ApiCallResponse.builder()
                .statusCode(200)
                .body(responseBody)
                .success(true)
                .durationMs(duration)
                .build();

            logApiCall(endpoint, request, response, ApiCallLog.Status.SUCCESS);
            log.info("API call completed in {}ms", duration);
            return response;

        } catch (WebClientResponseException e) {
            long duration = System.currentTimeMillis() - startTime;
            
            // Handle HTTP errors
            ApiCallResponse response = ApiCallResponse.builder()
                .statusCode(e.getStatusCode().value())
                .body(e.getResponseBodyAsString())
                .success(false)
                .errorMessage(e.getMessage())
                .durationMs(duration)
                .build();

            logApiCall(endpoint, request, response, ApiCallLog.Status.FAILED);
            log.error("API failed with status: {}", e.getStatusCode(), e);
            throw new RuntimeException("API call failed: " + e.getMessage(), e);

        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            
            ApiCallResponse response = ApiCallResponse.builder()
                .success(false)
                .errorMessage(e.getMessage())
                .durationMs(duration)
                .build();

            logApiCall(endpoint, request, response, ApiCallLog.Status.FAILED);
            log.error("Unexpected error calling API", e);
            throw new RuntimeException("API call failed: " + e.getMessage(), e);
        }
    }

    private void logApiCall(ApiEndpoint endpoint, ApiCallRequest request, 
                           ApiCallResponse response, ApiCallLog.Status status) {
        try {
            String headersJson = "{}";
            if (request.getHeaders() != null) {
                headersJson = jsonUtils.toJson(request.getHeaders());
            }

            ApiCallLog log = ApiCallLog.builder()
                .endpoint(endpoint)
                .requestUrl(request.getUrl())
                .requestHeaders(headersJson)
                .requestBody(request.getBody() != null ? jsonUtils.toJson(request.getBody()) : null)
                .responseStatus(response.getStatusCode())
                .responseBody(response.getBody())
                .status(status)
                .errorMessage(response.getErrorMessage())
                .durationMs(response.getDurationMs())
                .build();

            apiCallLogRepository.save(log);
        } catch (Exception e) {
            this.log.error("Failed to log API call", e);
        }
    }

    private String extractScheme(String url) {
        return url.startsWith("https") ? "https" : "http";
    }

    private String extractHost(String url) {
        String withoutScheme = url.replaceFirst("^https?://", "");
        int slashIndex = withoutScheme.indexOf('/');
        return slashIndex > 0 ? withoutScheme.substring(0, slashIndex) : withoutScheme;
    }

    private String extractPath(String url) {
        String withoutScheme = url.replaceFirst("^https?://", "");
        int slashIndex = withoutScheme.indexOf('/');
        return slashIndex > 0 ? withoutScheme.substring(slashIndex) : "/";
    }
}
