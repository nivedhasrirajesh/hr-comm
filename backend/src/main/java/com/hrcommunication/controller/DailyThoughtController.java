package com.hrcommunication.controller;

import com.hrcommunication.dto.ContentDtos.ThoughtRequest;
import com.hrcommunication.dto.ContentDtos.ThoughtResponse;
import com.hrcommunication.service.DailyThoughtService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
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

@Tag(name = "Daily thoughts")
@RestController
@RequestMapping("/api/thoughts")
@RequiredArgsConstructor
public class DailyThoughtController {

    private final DailyThoughtService dailyThoughtService;

    @GetMapping
    @PreAuthorize("hasRole('HR_ADMIN')")
    public List<ThoughtResponse> findAll() {
        return dailyThoughtService.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('HR_ADMIN')")
    public ThoughtResponse create(@Valid @RequestBody ThoughtRequest request) {
        return dailyThoughtService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('HR_ADMIN')")
    public ThoughtResponse update(@PathVariable Long id, @Valid @RequestBody ThoughtRequest request) {
        return dailyThoughtService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('HR_ADMIN')")
    public void delete(@PathVariable Long id) {
        dailyThoughtService.delete(id);
    }
}
