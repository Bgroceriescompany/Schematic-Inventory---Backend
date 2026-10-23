package com.bgroceries.mapping.repository;

import com.bgroceries.mapping.entity.IssueRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface IssueRequestRepository extends JpaRepository<IssueRequest, String> {
    Optional<IssueRequest> findByIssueNumber(String issueNumber);
    List<IssueRequest> findByStatus(String status);
    List<IssueRequest> findByRequestType(String requestType);
    List<IssueRequest> findByRequestedBy(String requestedBy);
}
