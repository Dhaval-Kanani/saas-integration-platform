package com.cloudeagle.integration.repository;

import com.cloudeagle.integration.model.entity.ApiEndpoint;
import com.cloudeagle.integration.model.entity.FieldMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FieldMappingRepository extends JpaRepository<FieldMapping, Long> {
    
    List<FieldMapping> findByEndpoint(ApiEndpoint endpoint);
    
    List<FieldMapping> findByEndpointOrderByIdAsc(ApiEndpoint endpoint);
}
