package com.hrcommunication.repository;

import com.hrcommunication.entity.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    List<Announcement> findAllByOrderByStartDateDescIdDesc();

    @Query("select a from Announcement a where a.startDate <= :day and a.endDate >= :day "
            + "order by a.startDate desc, a.id desc")
    List<Announcement> findActiveOn(LocalDate day);

    @Query("select a from Announcement a where a.notified = false and a.startDate <= :day and a.endDate >= :day")
    List<Announcement> findWaitingForNotification(LocalDate day);

    List<Announcement> findTop5ByOrderByCreatedAtDesc();
}
