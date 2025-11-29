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
@Table(name = "fetched_users", indexes = {
    @Index(name = "idx_provider_external_id", columnList = "provider_id,external_id"),
    @Index(name = "idx_fetched_at", columnList = "fetched_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FetchedUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_id", nullable = false)
    private ApiProvider provider;

    @Column(nullable = false)
    private String externalId;

    private String name;

    private String email;

    @Column(columnDefinition = "TEXT")
    private String userData;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime fetchedAt;

    @Column(unique = true)
    private String uniqueKey; // provider_id + external_id for deduplication
}
