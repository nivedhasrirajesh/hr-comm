package com.hrcommunication.service;

import com.hrcommunication.dto.ContentDtos.ThoughtRequest;
import com.hrcommunication.dto.ContentDtos.ThoughtResponse;
import com.hrcommunication.entity.DailyThought;
import com.hrcommunication.exception.ApiException;
import com.hrcommunication.mapper.ContentMapper;
import com.hrcommunication.repository.DailyThoughtRepository;
import com.hrcommunication.util.Texts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class DailyThoughtService {

    private final DailyThoughtRepository thoughtRepository;

    @Transactional(readOnly = true)
    public List<ThoughtResponse> findAll() {
        return thoughtRepository.findAllByOrderByThoughtDateDesc().stream().map(ContentMapper::toResponse).toList();
    }

    /** The thought for today, or the latest earlier one when HR has not added one for today. */
    @Transactional(readOnly = true)
    public Optional<ThoughtResponse> findToday() {
        return thoughtRepository.findFirstByThoughtDateLessThanEqualOrderByThoughtDateDesc(LocalDate.now())
                .map(ContentMapper::toResponse);
    }

    public ThoughtResponse create(ThoughtRequest request) {
        return save(new DailyThought(), request);
    }

    public ThoughtResponse update(Long id, ThoughtRequest request) {
        DailyThought thought = get(id);
        if (thought.getThoughtDate().isBefore(LocalDate.now())) {
            throw ApiException.conflict("A thought from a past day cannot be changed.");
        }
        return save(thought, request);
    }

    public void delete(Long id) {
        thoughtRepository.delete(get(id));
    }

    private ThoughtResponse save(DailyThought thought, ThoughtRequest request) {
        if (request.date().isBefore(LocalDate.now())) {
            throw ApiException.invalidField("date", "Choose today or a later day");
        }
        thoughtRepository.findByThoughtDate(request.date())
                .filter(other -> !other.getId().equals(thought.getId()))
                .ifPresent(other -> {
                    throw ApiException.conflict("date", "There is already a thought for this date");
                });
        thought.setContent(request.content().strip());
        thought.setAuthor(Texts.emptyToNull(request.author()));
        thought.setThoughtDate(request.date());
        return ContentMapper.toResponse(thoughtRepository.save(thought));
    }

    private DailyThought get(Long id) {
        return thoughtRepository.findById(id).orElseThrow(() -> ApiException.notFound("The daily thought"));
    }
}
