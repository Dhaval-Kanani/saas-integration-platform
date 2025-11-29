package com.cloudeagle.integration.repository;

import com.cloudeagle.integration.model.entity.ApiProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ApiProviderRepository extends JpaRepository<ApiProvider, Long> {
    
    Optional<ApiProvider> findByName(String name);
    
    Optional<ApiProvider> findByNameAndActiveTrue(String name);
}
