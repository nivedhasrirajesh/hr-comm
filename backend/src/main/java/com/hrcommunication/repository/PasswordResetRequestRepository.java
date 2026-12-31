package com.hrcommunication.repository;

import com.hrcommunication.entity.PasswordResetRequest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PasswordResetRequestRepository extends JpaRepository<PasswordResetRequest, Long> {

    boolean existsByUserId(Long userId);

    void deleteByUserId(Long userId);
}
