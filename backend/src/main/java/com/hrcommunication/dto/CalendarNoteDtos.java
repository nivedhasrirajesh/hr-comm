package com.hrcommunication.dto;

import com.hrcommunication.entity.NoteColor;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public final class CalendarNoteDtos {

    private CalendarNoteDtos() {
    }

    /** The time is optional. */
    public record NoteRequest(
            @NotBlank(message = "Enter a title") @Size(max = 120, message = "Use at most 120 characters") String title,
            @Size(max = 1000, message = "Use at most 1000 characters") String details,
            @NotNull(message = "Choose a date") LocalDate date,
            LocalTime time,
            @NotNull(message = "Choose a colour") NoteColor color) {
    }

    public record NoteResponse(Long id, String title, String details, LocalDate date, LocalTime time,
                               NoteColor color) {
    }
}
