package com.cloudeagle.integration.repository;

import com.cloudeagle.integration.model.entity.ApiCallLog;
import com.cloudeagle.integration.model.entity.ApiEndpoint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ApiCallLogRepository extends JpaRepository<ApiCallLog, Long> {
    
    List<ApiCallLog> findByEndpointOrderByTimestampDesc(ApiEndpoint endpoint);
    
    @Query("SELECT l FROM ApiCallLog l WHERE l.endpoint = :endpoint " +
           "AND l.timestamp >= :since ORDER BY l.timestamp DESC")
    List<ApiCallLog> findRecentByEndpoint(ApiEndpoint endpoint, LocalDateTime since);
    
    @Query("SELECT l FROM ApiCallLog l WHERE l.status = :status " +
           "ORDER BY l.timestamp DESC")
    List<ApiCallLog> findByStatus(ApiCallLog.Status status);
}
