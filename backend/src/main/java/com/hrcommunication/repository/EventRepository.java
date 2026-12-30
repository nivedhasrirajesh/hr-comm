package com.hrcommunication.repository;

import com.hrcommunication.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findAllByOrderByStartAtDesc();

    List<Event> findByEndAtAfterOrderByStartAt(LocalDateTime time);

    List<Event> findTop5ByOrderByCreatedAtDesc();
}
