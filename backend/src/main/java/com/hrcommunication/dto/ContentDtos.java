package com.hrcommunication.dto;

import com.hrcommunication.entity.HolidayType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Requests and responses for the content that HR publishes. */
public final class ContentDtos {

    private ContentDtos() {
    }

    public enum EventStatus {
        UPCOMING, ONGOING, COMPLETED
    }

    public enum AnnouncementStatus {
        SCHEDULED, ACTIVE, EXPIRED
    }

    public record HolidayRequest(
            @NotBlank(message = "Enter a name") @Size(max = 120, message = "Use at most 120 characters") String name,
            @NotNull(message = "Choose a date") LocalDate date,
            @NotNull(message = "Choose a type") HolidayType type,
            @Size(max = 500, message = "Use at most 500 characters") String description,
            @NotNull(message = "Choose whether to publish it") Boolean published) {
    }

    public record HolidayResponse(Long id, String name, LocalDate date, HolidayType type, String description,
                                  boolean published) {
    }

    public record EventRequest(
            @NotBlank(message = "Enter a title") @Size(max = 150, message = "Use at most 150 characters") String title,
            @NotBlank(message = "Enter a description") @Size(max = 2000, message = "Use at most 2000 characters")
            String description,
            @NotBlank(message = "Enter a venue") @Size(max = 150, message = "Use at most 150 characters") String venue,
            @NotNull(message = "Choose a start") LocalDateTime startAt,
            @NotNull(message = "Choose an end") LocalDateTime endAt) {
    }

    public record EventResponse(Long id, String title, String description, String venue, LocalDateTime startAt,
                                LocalDateTime endAt, EventStatus status) {
    }

    public record AnnouncementRequest(
            @NotBlank(message = "Enter a title") @Size(max = 150, message = "Use at most 150 characters") String title,
            @NotBlank(message = "Enter the content") @Size(max = 4000, message = "Use at most 4000 characters")
            String content,
            @NotNull(message = "Choose a start date") LocalDate startDate,
            @NotNull(message = "Choose an end date") LocalDate endDate) {
    }

    public record AnnouncementResponse(Long id, String title, String content, LocalDate startDate, LocalDate endDate,
                                       AnnouncementStatus status) {
    }

    public record ThoughtRequest(
            @NotBlank(message = "Enter a thought") @Size(max = 500, message = "Use at most 500 characters")
            String content,
            @Size(max = 100, message = "Use at most 100 characters") String author,
            @NotNull(message = "Choose a date") LocalDate date) {
    }

    public record ThoughtResponse(Long id, String content, String author, LocalDate date) {
    }
}
