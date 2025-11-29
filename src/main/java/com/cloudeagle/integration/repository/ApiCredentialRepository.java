package com.cloudeagle.integration.repository;

import com.cloudeagle.integration.model.entity.ApiCredential;
import com.cloudeagle.integration.model.entity.ApiProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ApiCredentialRepository extends JpaRepository<ApiCredential, Long> {
    
    Optional<ApiCredential> findByProviderAndEnvironmentAndActiveTrue(
        ApiProvider provider, 
        ApiCredential.Environment environment
    );
}
