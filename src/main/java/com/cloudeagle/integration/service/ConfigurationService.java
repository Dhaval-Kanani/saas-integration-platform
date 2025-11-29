package com.cloudeagle.integration.service;

import com.cloudeagle.integration.model.entity.ApiCredential;
import com.cloudeagle.integration.model.entity.ApiEndpoint;
import com.cloudeagle.integration.model.entity.ApiProvider;
import com.cloudeagle.integration.repository.ApiCredentialRepository;
import com.cloudeagle.integration.repository.ApiEndpointRepository;
import com.cloudeagle.integration.repository.ApiProviderRepository;
import com.cloudeagle.integration.util.EncryptionUtils;
import com.cloudeagle.integration.util.JsonUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConfigurationService {
    private final ApiProviderRepository apiProviderRepository;
    private final ApiEndpointRepository apiEndpointRepository;
    private final ApiCredentialRepository apiCredentialRepository;
    private final EncryptionUtils encryptionUtils;
    private final JsonUtils jsonUtils;

    // Get provider by name
    @Transactional(readOnly = true)
    public ApiProvider getProvider(String providerName) {
        return apiProviderRepository.findByNameAndActiveTrue(providerName)
            .orElseThrow(() -> new RuntimeException("Provider not found: " + providerName));
    }

    @Transactional(readOnly = true)
    public ApiEndpoint getEndpoint(String providerName, String endpointName) {
        ApiProvider provider = getProvider(providerName);
        return apiEndpointRepository.findByProviderAndNameAndActiveTrue(provider, endpointName)
            .orElseThrow(() -> new RuntimeException(
                "Endpoint not found: " + endpointName + " for provider: " + providerName));
    }

    @Transactional(readOnly = true)
    public List<ApiEndpoint> getProviderEndpoints(String providerName) {
        ApiProvider provider = getProvider(providerName);
        return apiEndpointRepository.findByProviderAndActiveTrue(provider);
    }

    // Get decrypted auth token
    @Transactional(readOnly = true)
    public String getAuthToken(String providerName, ApiCredential.Environment environment) {
        ApiProvider provider = getProvider(providerName);
        ApiCredential credential = apiCredentialRepository
            .findByProviderAndEnvironmentAndActiveTrue(provider, environment)
            .orElseThrow(() -> new RuntimeException(
                "Credentials not found for provider: " + providerName + ", env: " + environment));

        return encryptionUtils.decrypt(credential.getAuthDataEncrypted());
    }

    // Save encrypted credentials
    @Transactional
    public void saveCredentials(String providerName, String authToken, 
                               ApiCredential.Environment environment) {
        ApiProvider provider = getProvider(providerName);
        
        String encryptedToken = encryptionUtils.encrypt(authToken);
        
        ApiCredential credential = ApiCredential.builder()
            .provider(provider)
            .environment(environment)
            .authDataEncrypted(encryptedToken)
            .active(true)
            .build();
        
        apiCredentialRepository.save(credential);
        log.info("Saved credentials for {} ({})", providerName, environment);
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> getPaginationConfig(ApiEndpoint endpoint) {
        if (endpoint.getPaginationConfig() == null) {
            return new HashMap<>();
        }
        return jsonUtils.jsonToMap(endpoint.getPaginationConfig());
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> getRequestConfig(ApiEndpoint endpoint) {
        if (endpoint.getRequestConfig() == null) {
            return new HashMap<>();
        }
        return jsonUtils.jsonToMap(endpoint.getRequestConfig());
    }
}
