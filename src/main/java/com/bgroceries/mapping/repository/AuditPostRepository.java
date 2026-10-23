package com.bgroceries.mapping.repository;

import com.bgroceries.mapping.entity.AuditPost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditPostRepository extends JpaRepository<AuditPost, String> {

    List<AuditPost> findAllByOrderByCreatedAtDesc();

    List<AuditPost> findByTypeOrderByCreatedAtDesc(String type);

    List<AuditPost> findByStatusOrderByCreatedAtDesc(String status);

    List<AuditPost> findByLocationCodeOrderByCreatedAtDesc(String locationCode);

    @Query("SELECT a FROM AuditPost a WHERE " +
           "LOWER(a.locationCode) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(a.productSku) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(a.productName) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(a.authorUsername) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(a.authorFullName) LIKE LOWER(CONCAT('%', :kw, '%')) OR " +
           "LOWER(a.note) LIKE LOWER(CONCAT('%', :kw, '%')) " +
           "ORDER BY a.createdAt DESC")
    List<AuditPost> search(@Param("kw") String kw);
}
