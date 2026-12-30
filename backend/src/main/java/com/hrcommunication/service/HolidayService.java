package com.hrcommunication.service;

import com.hrcommunication.dto.ContentDtos.HolidayRequest;
import com.hrcommunication.dto.ContentDtos.HolidayResponse;
import com.hrcommunication.entity.Holiday;
import com.hrcommunication.exception.ApiException;
import com.hrcommunication.mapper.ContentMapper;
import com.hrcommunication.repository.HolidayRepository;
import com.hrcommunication.util.Texts;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class HolidayService {

    private final HolidayRepository holidayRepository;

    /** HR also sees drafts. Everyone else sees published holidays only. */
    @Transactional(readOnly = true)
    public List<HolidayResponse> findAll(boolean includeDrafts) {
        List<Holiday> holidays = includeDrafts
                ? holidayRepository.findAllByOrderByHolidayDate()
                : holidayRepository.findByPublishedTrueOrderByHolidayDate();
        return holidays.stream().map(ContentMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<HolidayResponse> findUpcoming() {
        return holidayRepository
                .findByPublishedTrueAndHolidayDateGreaterThanEqualOrderByHolidayDate(LocalDate.now()).stream()
                .map(ContentMapper::toResponse).toList();
    }

    public HolidayResponse create(HolidayRequest request) {
        return save(new Holiday(), request);
    }

    public HolidayResponse update(Long id, HolidayRequest request) {
        return save(get(id), request);
    }

    public void delete(Long id) {
        holidayRepository.delete(get(id));
    }

    private HolidayResponse save(Holiday holiday, HolidayRequest request) {
        // An older holiday can still be corrected as long as its date stays the same.
        if (!request.date().equals(holiday.getHolidayDate()) && request.date().isBefore(LocalDate.now())) {
            throw ApiException.invalidField("date", "Choose today or a later day");
        }
        String name = request.name().strip();
        holidayRepository.findByHolidayDateAndNameIgnoreCase(request.date(), name)
                .filter(other -> !other.getId().equals(holiday.getId()))
                .ifPresent(other -> {
                    throw ApiException.conflict("name", "This holiday already exists on that date");
                });
        holiday.setName(name);
        holiday.setHolidayDate(request.date());
        holiday.setType(request.type());
        holiday.setDescription(Texts.emptyToNull(request.description()));
        holiday.setPublished(request.published());
        return ContentMapper.toResponse(holidayRepository.save(holiday));
    }

    private Holiday get(Long id) {
        return holidayRepository.findById(id).orElseThrow(() -> ApiException.notFound("The holiday"));
    }
}
