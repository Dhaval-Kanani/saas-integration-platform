package com.cloudeagle.integration.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "api_call_logs", indexes = {
    @Index(name = "idx_endpoint_timestamp", columnList = "endpoint_id,timestamp"),
    @Index(name = "idx_status_timestamp", columnList = "status,timestamp")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiCallLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "endpoint_id", nullable = false)
    private ApiEndpoint endpoint;

    private String requestUrl;

    @Column(columnDefinition = "TEXT")
    private String requestHeaders;

    @Column(columnDefinition = "TEXT")
    private String requestBody;

    private Integer responseStatus;

    @Column(columnDefinition = "TEXT")
    private String responseBody;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    private String errorMessage;

    private Long durationMs;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime timestamp;

    public enum Status {
        SUCCESS,
        FAILED,
        RETRYING
    }
}
