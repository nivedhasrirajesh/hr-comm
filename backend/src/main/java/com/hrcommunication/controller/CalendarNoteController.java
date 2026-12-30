package com.hrcommunication.controller;

import com.hrcommunication.dto.CalendarNoteDtos.NoteRequest;
import com.hrcommunication.dto.CalendarNoteDtos.NoteResponse;
import com.hrcommunication.security.CurrentUser;
import com.hrcommunication.service.CalendarNoteService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Calendar notes", description = "Private notes of the signed-in user")
@RestController
@RequestMapping("/api/calendar-notes")
@RequiredArgsConstructor
public class CalendarNoteController {

    private final CalendarNoteService noteService;

    @GetMapping
    public List<NoteResponse> findAll(@AuthenticationPrincipal CurrentUser user) {
        return noteService.findFor(user.id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NoteResponse create(@Valid @RequestBody NoteRequest request, @AuthenticationPrincipal CurrentUser user) {
        return noteService.create(request, user.id());
    }

    @PutMapping("/{id}")
    public NoteResponse update(@PathVariable Long id, @Valid @RequestBody NoteRequest request,
                               @AuthenticationPrincipal CurrentUser user) {
        return noteService.update(id, request, user.id());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @AuthenticationPrincipal CurrentUser user) {
        noteService.delete(id, user.id());
    }
}
