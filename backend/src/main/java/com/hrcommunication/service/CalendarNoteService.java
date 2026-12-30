package com.hrcommunication.service;

import com.hrcommunication.dto.CalendarNoteDtos.NoteRequest;
import com.hrcommunication.dto.CalendarNoteDtos.NoteResponse;
import com.hrcommunication.entity.CalendarNote;
import com.hrcommunication.exception.ApiException;
import com.hrcommunication.notification.NotificationService;
import com.hrcommunication.repository.CalendarNoteRepository;
import com.hrcommunication.repository.UserRepository;
import com.hrcommunication.util.Texts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

/** Private calendar notes. Each user only reaches their own. */
@Service
@Transactional
@RequiredArgsConstructor
public class CalendarNoteService {

    /** Notes without a time are announced at this hour. */
    private static final LocalTime MORNING = LocalTime.of(8, 0);
    private static final int HOURS_BEFORE = 1;

    private final CalendarNoteRepository noteRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Transactional(readOnly = true)
    public List<NoteResponse> findFor(Long userId) {
        return noteRepository.findByUserIdOrderByNoteDateAscNoteTimeAscIdAsc(userId).stream()
                .map(this::toResponse).toList();
    }

    public NoteResponse create(NoteRequest request, Long userId) {
        CalendarNote note = new CalendarNote();
        note.setUser(userRepository.getReferenceById(userId));
        applyRequest(note, request);
        return toResponse(noteRepository.save(note));
    }

    public NoteResponse update(Long id, NoteRequest request, Long userId) {
        CalendarNote note = get(id, userId);
        applyRequest(note, request);
        return toResponse(note);
    }

    public void delete(Long id, Long userId) {
        noteRepository.delete(get(id, userId));
    }

    /**
     * Called by the scheduler. A note with a time is announced one hour before,
     * any other note at 8:00 on its day.
     */
    public void sendReminders(LocalDateTime now) {
        LocalDate today = now.toLocalDate();
        noteRepository.findByRemindedFalseAndUserActiveTrueAndNoteDateBetween(today, today.plusDays(1)).stream()
                .filter(note -> !reminderTime(note).isAfter(now))
                .forEach(note -> {
                    note.setReminded(true);
                    String time = note.getNoteTime() == null ? "Today" : "At " + note.getNoteTime();
                    notificationService.remindUser(note.getUser(), "Calendar reminder",
                            time + ": " + note.getTitle(), "/calendar?date=" + note.getNoteDate());
                });
    }

    private LocalDateTime reminderTime(CalendarNote note) {
        return note.getNoteTime() == null
                ? note.getNoteDate().atTime(MORNING)
                : note.getNoteDate().atTime(note.getNoteTime()).minusHours(HOURS_BEFORE);
    }

    private void applyRequest(CalendarNote note, NoteRequest request) {
        boolean moved = !request.date().equals(note.getNoteDate())
                || !Objects.equals(request.time(), note.getNoteTime());
        note.setTitle(request.title().strip());
        note.setDetails(Texts.emptyToNull(request.details()));
        note.setNoteDate(request.date());
        note.setNoteTime(request.time());
        note.setColor(request.color());
        if (moved) {
            // No reminder for something that is already over when it is written down.
            LocalDateTime moment = request.date().atTime(request.time() == null ? MORNING : request.time());
            note.setReminded(!moment.isAfter(LocalDateTime.now()));
        }
    }

    private CalendarNote get(Long id, Long userId) {
        return noteRepository.findByIdAndUserId(id, userId).orElseThrow(() -> ApiException.notFound("The note"));
    }

    private NoteResponse toResponse(CalendarNote note) {
        return new NoteResponse(note.getId(), note.getTitle(), note.getDetails(), note.getNoteDate(),
                note.getNoteTime(), note.getColor());
    }
}
