package com.cloudeagle.integration.controller;

import com.cloudeagle.integration.model.dto.UserDataDto;
import com.cloudeagle.integration.model.entity.ApiCredential;
import com.cloudeagle.integration.model.entity.FetchedUser;
import com.cloudeagle.integration.service.CalendlyIntegrationService;
import com.cloudeagle.integration.util.JsonUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/integrations/calendly")
@RequiredArgsConstructor
@Slf4j
public class CalendlyIntegrationController {

    private final CalendlyIntegrationService calendlyIntegrationService;
    private final JsonUtils jsonUtils;

    // Sync users from Calendly API
    @PostMapping("/sync")
    public ResponseEntity<Map<String, Object>> syncUsers(
            @RequestParam String organizationUri,
            @RequestParam(defaultValue = "SANDBOX") String environment) {
        
        log.info("Starting sync for org: {}", organizationUri);

        try {
            // Convert string to enum
            ApiCredential.Environment env = ApiCredential.Environment.valueOf(environment.toUpperCase());
            
            // Call service to fetch users
            int count = calendlyIntegrationService.fetchAndStoreUsers(organizationUri, env);

            // Build response
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("usersFetched", count);
            result.put("message", "Synced " + count + " users successfully");

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            log.error("Error syncing users: " + e.getMessage(), e);
            Map<String, Object> err = new HashMap<>();
            err.put("success", false);
            err.put("error", e.getMessage());
            return ResponseEntity.status(500).body(err);
        }
    }

    /**
     * Get all fetched users
     * GET /api/integrations/calendly/users
     */
    @GetMapping("/users")
    public ResponseEntity<List<UserDataDto>> getAllUsers() {
        log.info("Fetching all Calendly users");

        List<FetchedUser> users = calendlyIntegrationService.getAllFetchedUsers();
        
        List<UserDataDto> userDtos = users.stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());

        return ResponseEntity.ok(userDtos);
    }

    @GetMapping("/count")
    public ResponseEntity<Map<String, Object>> getUserCount() {
        long count = calendlyIntegrationService.getUserCount();
        Map<String, Object> response = new HashMap<>();
        response.put("count", count);
        return ResponseEntity.ok(response);
    }
    // Convert entity to DTO for API response
    private UserDataDto convertToDto(FetchedUser user) {
        Map<String, Object> userData = null;
        if (user.getUserData() != null) {
            userData = jsonUtils.jsonToMap(user.getUserData());
        }
        
        return UserDataDto.builder()
            .id(user.getId())
            .externalId(user.getExternalId())
            .name(user.getName())
            .email(user.getEmail())
            .providerName("Calendly")
            .userData(userData)
            .fetchedAt(user.getFetchedAt())
            .build();
    }
}
