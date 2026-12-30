package com.hrcommunication.repository;

import com.hrcommunication.entity.ChatHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatHistoryRepository extends JpaRepository<ChatHistory, Long> {

    List<ChatHistory> findTop30ByUserIdOrderByIdDesc(Long userId);
}
