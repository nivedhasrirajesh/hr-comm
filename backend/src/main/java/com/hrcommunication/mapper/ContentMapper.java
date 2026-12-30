package com.hrcommunication.mapper;

import com.hrcommunication.dto.ContentDtos.AnnouncementResponse;
import com.hrcommunication.dto.ContentDtos.AnnouncementStatus;
import com.hrcommunication.dto.ContentDtos.EventResponse;
import com.hrcommunication.dto.ContentDtos.EventStatus;
import com.hrcommunication.dto.ContentDtos.HolidayResponse;
import com.hrcommunication.dto.ContentDtos.ThoughtResponse;
import com.hrcommunication.entity.Announcement;
import com.hrcommunication.entity.DailyThought;
import com.hrcommunication.entity.Event;
import com.hrcommunication.entity.Holiday;

import java.time.LocalDate;
import java.time.LocalDateTime;

public final class ContentMapper {

    private ContentMapper() {
    }

    public static HolidayResponse toResponse(Holiday holiday) {
        return new HolidayResponse(holiday.getId(), holiday.getName(), holiday.getHolidayDate(), holiday.getType(),
                holiday.getDescription(), holiday.isPublished());
    }

    public static EventResponse toResponse(Event event) {
        LocalDateTime now = LocalDateTime.now();
        EventStatus status = EventStatus.ONGOING;
        if (event.getStartAt().isAfter(now)) {
            status = EventStatus.UPCOMING;
        } else if (!event.getEndAt().isAfter(now)) {
            status = EventStatus.COMPLETED;
        }
        return new EventResponse(event.getId(), event.getTitle(), event.getDescription(), event.getVenue(),
                event.getStartAt(), event.getEndAt(), status);
    }

    public static AnnouncementResponse toResponse(Announcement item) {
        LocalDate today = LocalDate.now();
        AnnouncementStatus status = AnnouncementStatus.ACTIVE;
        if (item.getStartDate().isAfter(today)) {
            status = AnnouncementStatus.SCHEDULED;
        } else if (item.getEndDate().isBefore(today)) {
            status = AnnouncementStatus.EXPIRED;
        }
        return new AnnouncementResponse(item.getId(), item.getTitle(), item.getContent(), item.getStartDate(),
                item.getEndDate(), status);
    }

    public static ThoughtResponse toResponse(DailyThought thought) {
        return new ThoughtResponse(thought.getId(), thought.getContent(), thought.getAuthor(),
                thought.getThoughtDate());
    }
}
