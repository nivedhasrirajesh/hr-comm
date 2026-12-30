package com.hrcommunication.repository;

import com.hrcommunication.entity.DailyThought;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DailyThoughtRepository extends JpaRepository<DailyThought, Long> {

    List<DailyThought> findAllByOrderByThoughtDateDesc();

    Optional<DailyThought> findByThoughtDate(LocalDate date);

    Optional<DailyThought> findFirstByThoughtDateLessThanEqualOrderByThoughtDateDesc(LocalDate date);
}
