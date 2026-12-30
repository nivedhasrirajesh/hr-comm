package com.hrcommunication.repository;

import com.hrcommunication.entity.Holiday;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface HolidayRepository extends JpaRepository<Holiday, Long> {

    List<Holiday> findAllByOrderByHolidayDate();

    List<Holiday> findByPublishedTrueOrderByHolidayDate();

    List<Holiday> findByPublishedTrueAndHolidayDateGreaterThanEqualOrderByHolidayDate(LocalDate from);

    Optional<Holiday> findByHolidayDateAndNameIgnoreCase(LocalDate date, String name);
}
