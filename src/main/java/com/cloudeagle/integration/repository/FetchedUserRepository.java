package com.cloudeagle.integration.repository;

import com.cloudeagle.integration.model.entity.ApiProvider;
import com.cloudeagle.integration.model.entity.FetchedUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FetchedUserRepository extends JpaRepository<FetchedUser, Long> {
    
    List<FetchedUser> findByProvider(ApiProvider provider);
    
    List<FetchedUser> findByProviderOrderByFetchedAtDesc(ApiProvider provider);
    
    @Query("SELECT COUNT(u) FROM FetchedUser u WHERE u.provider = :provider AND u.fetchedAt >= :since")
    long countByProviderAndFetchedAtAfter(ApiProvider provider, LocalDateTime since);
    
    boolean existsByUniqueKey(String uniqueKey);
}
