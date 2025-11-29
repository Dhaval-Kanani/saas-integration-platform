package com.cloudeagle.integration.service;

import com.cloudeagle.integration.model.dto.ApiCallRequest;
import com.cloudeagle.integration.model.dto.ApiCallResponse;
import com.cloudeagle.integration.model.entity.*;
import com.cloudeagle.integration.repository.FetchedUserRepository;
import com.cloudeagle.integration.util.JsonUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class CalendlyIntegrationService {

    private final GenericApiClient apiClient;
    private final ConfigurationService configurationService;
    private final FieldMappingService fieldMappingService;
    private final FetchedUserRepository fetchedUserRepository;
    private final JsonUtils jsonUtils;

    private static final String PROVIDER_NAME = "Calendly";
    private static final String LIST_USERS_ENDPOINT = "list_users";

    // Fetch all users from Calendly and store them
    @Transactional
    public int fetchAndStoreUsers(String organizationUri, ApiCredential.Environment environment) {
        log.info("Fetching users from Calendly org: {}", organizationUri);

        ApiProvider provider = configurationService.getProvider(PROVIDER_NAME);
        ApiEndpoint endpoint = configurationService.getEndpoint(PROVIDER_NAME, LIST_USERS_ENDPOINT);
        String authToken = configurationService.getAuthToken(PROVIDER_NAME, environment);

        int totalUsersFetched = 0;
        String nextPageToken = null;
        boolean hasMorePages = true;

        // Loop through pages
        while (hasMorePages) {
            ApiCallResponse response = fetchUsersPage(
                provider, endpoint, authToken, organizationUri, nextPageToken
            );

            if (!response.getSuccess()) {
                throw new RuntimeException("Failed to fetch users: " + response.getErrorMessage());
            }

            // Parse the response
            Map<String, Object> responseData = jsonUtils.jsonToMap(response.getBody());
            List<Map<String, Object>> users = extractUsers(responseData);

            // Store users
            for (Map<String, Object> userData : users) {
                storeUser(provider, endpoint, userData);
                totalUsersFetched++;
            }

            // Check for next page
            nextPageToken = extractNextPageToken(responseData);
            hasMorePages = nextPageToken != null && !nextPageToken.isEmpty();

            log.info("Fetched {} users so far. Has more pages: {}", totalUsersFetched, hasMorePages);
        }

        log.info("Calendly user sync completed. Total users fetched: {}", totalUsersFetched);
        return totalUsersFetched;
    }

    private ApiCallResponse fetchUsersPage(ApiProvider provider, ApiEndpoint endpoint, 
                                          String authToken, String organizationUri, 
                                          String pageToken) {
        String url = provider.getBaseUrl() + endpoint.getEndpointPath();

        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + authToken);
        headers.put("Content-Type", "application/json");

        Map<String, String> queryParams = new HashMap<>();
        queryParams.put("organization", organizationUri);
        
        Map<String, Object> paginationConfig = configurationService.getPaginationConfig(endpoint);
        if (pageToken != null) {
            String pageTokenParam = (String) paginationConfig.get("pageTokenParam");
            queryParams.put(pageTokenParam, pageToken);
        }
        
        Integer pageSize = (Integer) paginationConfig.get("defaultPageSize");
        if (pageSize != null) {
            String countParam = (String) paginationConfig.get("countParam");
            queryParams.put(countParam, String.valueOf(pageSize));
        }

        ApiCallRequest request = ApiCallRequest.builder()
            .url(url)
            .method("GET")
            .headers(headers)
            .queryParams(queryParams)
            .build();

        return apiClient.callApi(request, endpoint);
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> extractUsers(Map<String, Object> responseData) {
        // Calendly API returns users in "collection" array
        Object collection = responseData.get("collection");
        if (collection instanceof List) {
            return (List<Map<String, Object>>) collection;
        }
        return new ArrayList<>();
    }

    @SuppressWarnings("unchecked")
    private String extractNextPageToken(Map<String, Object> responseData) {
        // Calendly pagination structure: { "pagination": { "next_page_token": "..." } }
        Object pagination = responseData.get("pagination");
        if (pagination instanceof Map) {
            Object token = ((Map<String, Object>) pagination).get("next_page_token");
            return token != null ? token.toString() : null;
        }
        return null;
    }

    private void storeUser(ApiProvider provider, ApiEndpoint endpoint, 
                          Map<String, Object> userData) {
        try {
            // Transform external data to internal format
            Map<String, Object> transformedData = 
                fieldMappingService.transformData(endpoint, userData);

            String externalId = (String) transformedData.get("externalId");
            if (externalId == null) {
                log.warn("Missing externalId, skipping user");
                return;
            }

            String uniqueKey = provider.getId() + "_" + externalId;

            // Skip if already exists
            if (fetchedUserRepository.existsByUniqueKey(uniqueKey)) {
                log.debug("User {} already exists", externalId);
                return;
            }

            // Save to database
            String userDataJson = jsonUtils.toJson(transformedData);

            FetchedUser user = FetchedUser.builder()
                .provider(provider)
                .externalId(externalId)
                .name((String) transformedData.get("name"))
                .email((String) transformedData.get("email"))
                .userData(userDataJson)
                .uniqueKey(uniqueKey)
                .build();

            fetchedUserRepository.save(user);
            log.debug("Stored user: {} ({})", user.getName(), user.getExternalId());

        } catch (Exception e) {
            log.error("Failed to store user data: {}", userData, e);
        }
    }

    @Transactional(readOnly = true)
    public List<FetchedUser> getAllFetchedUsers() {
        ApiProvider provider = configurationService.getProvider(PROVIDER_NAME);
        return fetchedUserRepository.findByProviderOrderByFetchedAtDesc(provider);
    }

    @Transactional(readOnly = true)
    public long getUserCount() {
        ApiProvider provider = configurationService.getProvider(PROVIDER_NAME);
        return fetchedUserRepository.findByProvider(provider).size();
    }
}
