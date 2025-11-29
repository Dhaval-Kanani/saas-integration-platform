package com.cloudeagle.integration.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDataDto {
    
    private Long id;
    private String externalId;
    private String name;
    private String email;
    private String providerName;
    private Map<String, Object> userData;
    private LocalDateTime fetchedAt;
}
