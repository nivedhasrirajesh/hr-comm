package com.hrcommunication.repository;

import com.hrcommunication.entity.ApprovalHistory;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApprovalHistoryRepository extends JpaRepository<ApprovalHistory, Long> {

    @EntityGraph(attributePaths = {"approver", "resignation.employee"})
    List<ApprovalHistory> findTop5ByOrderByCreatedAtDesc();
}
