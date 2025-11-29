package com.cloudeagle.integration.repository;

import com.cloudeagle.integration.model.entity.ApiEndpoint;
import com.cloudeagle.integration.model.entity.ApiProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApiEndpointRepository extends JpaRepository<ApiEndpoint, Long> {
    
    List<ApiEndpoint> findByProviderAndActiveTrue(ApiProvider provider);
    
    Optional<ApiEndpoint> findByProviderAndNameAndActiveTrue(ApiProvider provider, String name);
}
