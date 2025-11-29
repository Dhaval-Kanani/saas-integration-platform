package com.cloudeagle.integration.controller;

import com.cloudeagle.integration.model.entity.ApiCredential;
import com.cloudeagle.integration.service.ConfigurationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/configuration")
@RequiredArgsConstructor
@Slf4j
public class ConfigurationController {

    private final ConfigurationService configurationService;

    // Save API credentials
    @PostMapping("/credentials")
    public ResponseEntity<Map<String, Object>> saveCredentials(
            @RequestParam String providerName,
            @RequestParam String authToken,
            @RequestParam(defaultValue = "SANDBOX") String environment) {
        
        log.info("Saving creds for: {}", providerName);

        try {
            ApiCredential.Environment env = ApiCredential.Environment.valueOf(environment.toUpperCase());
            configurationService.saveCredentials(providerName, authToken, env);

            Map<String, Object> resp = new HashMap<>();
            resp.put("success", true);
            resp.put("message", "Credentials saved");

            return ResponseEntity.ok(resp);

        } catch (Exception e) {
            log.error("Error saving credentials: " + e.getMessage());
            Map<String, Object> err = new HashMap<>();
            err.put("success", false);
            err.put("error", e.getMessage());
            return ResponseEntity.status(500).body(err);
        }
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> status = new HashMap<>();
        status.put("status", "UP");
        status.put("application", "CloudEagle Integration Builder");
        return ResponseEntity.ok(status);
    }
}
