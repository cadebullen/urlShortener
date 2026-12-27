package com.example.urlshortener;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface UrlRepository extends JpaRepository<UrlMapping, Long> {
    UrlMapping findByShortCode(String shortCode);

    @Modifying
    @Query("delete from UrlMapping m where m.expiresAt < :time")
    void deleteByExpiresAtBefore(@Param("time") LocalDateTime time);
}