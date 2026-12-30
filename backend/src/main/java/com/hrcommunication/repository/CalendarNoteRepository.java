package com.hrcommunication.repository;

import com.hrcommunication.entity.CalendarNote;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Every lookup for a page includes the user, so nobody can reach the notes of another person. */
public interface CalendarNoteRepository extends JpaRepository<CalendarNote, Long> {

    List<CalendarNote> findByUserIdOrderByNoteDateAscNoteTimeAscIdAsc(Long userId);

    Optional<CalendarNote> findByIdAndUserId(Long id, Long userId);

    @EntityGraph(attributePaths = "user")
    List<CalendarNote> findByRemindedFalseAndUserActiveTrueAndNoteDateBetween(LocalDate from, LocalDate to);
}
