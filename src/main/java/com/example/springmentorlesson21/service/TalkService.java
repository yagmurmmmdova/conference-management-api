package com.example.springmentorlesson21.service;

import com.example.springmentorlesson21.entity.SpeakerEntity;
import com.example.springmentorlesson21.entity.TalkEntity;
import com.example.springmentorlesson21.exception.BusinessRuleException;
import com.example.springmentorlesson21.exception.ResourceNotFoundException;
import com.example.springmentorlesson21.mapper.TalkMapper;
import com.example.springmentorlesson21.model.TalkRequestDto;
import com.example.springmentorlesson21.model.TalkResponseDto;
import com.example.springmentorlesson21.model.TalkStatus;
import com.example.springmentorlesson21.repository.SpeakerRepository;
import com.example.springmentorlesson21.repository.TalkRepository;
import com.example.springmentorlesson21.specification.TalkSpecifications;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@Slf4j
public class TalkService {
    private final TalkRepository talkRepository;
    private final TalkMapper talkMapper;
    private final SpeakerRepository speakerRepository;
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("title", "room", "durationMinutes");

    @Transactional
    public TalkResponseDto saveTalk(TalkRequestDto talkRequestDto) {
        log.debug("Attempting to save a new talk");

        SpeakerEntity speaker = speakerRepository.findById(talkRequestDto.getSpeakerId())
                .orElseThrow(() -> new ResourceNotFoundException("Speaker not found with id: " +
                        talkRequestDto.getSpeakerId()));

        int existingTalkCounts = talkRepository.countBySpeakerId(talkRequestDto.getSpeakerId());

        if (existingTalkCounts >= 3) {
            throw new BusinessRuleException("A speaker can have at most 3 talks!");
        }

        if (talkRequestDto.getDurationMinutes() < 15 || talkRequestDto.getDurationMinutes() > 90) {
            throw new BusinessRuleException("Talk duration must be between 15 and 90 minutes.");
        }
        TalkEntity entity = talkMapper.toEntity(talkRequestDto);
        entity.setSpeaker(speaker);
        entity.setStatus(TalkStatus.SCHEDULED);
        TalkEntity talkEntity = talkRepository.save(entity);

        log.info("Talk created with id: {}", talkEntity.getId());
        return talkMapper.toTalk(talkEntity);
    }

    @Transactional(readOnly = true)
    public Page<TalkResponseDto> getTalks(int page, int size, String sortBy, String direction) {
        log.debug("Fetching talks with page={}, size={}, sortBy={}, direction={}", page, size, sortBy, direction);

        Pageable pageable = buildPageable(page, size, sortBy, direction);
        return talkRepository.findAll(pageable).map(talkMapper::toTalk);
    }

    private Pageable buildPageable(int page, int size, String sortBy, String direction) {
        if (page < 0) {
            log.warn("Invalid page index: {}", page);
            throw new BusinessRuleException("Page index must be 0 or greater");
        }
        if (size < 1 || size > 50) {
            log.warn("Invalid page size: {}", size);
            throw new BusinessRuleException("Page size must be between 1 and 50");
        }
        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            log.warn("Invalid sortBy parameter: {}", sortBy);
            throw new BusinessRuleException("Sorting is allowed only by: title, room, durationMinutes");
        }
        if (!"asc".equalsIgnoreCase(direction) && !"desc".equalsIgnoreCase(direction)) {
            log.warn("Invalid sort direction: {}", direction);
            throw new BusinessRuleException("Direction must be 'asc' or 'desc'");
        }

        Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
        return PageRequest.of(page, size, sort);
    }

    @Transactional(readOnly = true)
    public TalkResponseDto getTalkById(int id) {
        log.debug("Fetching talk with id: {}", id);

        TalkEntity talkEntity = talkRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Talk not found with id: " + id));

        return talkMapper.toTalk(talkEntity);
    }

    @Transactional
    public TalkResponseDto updateTalk(int id, TalkRequestDto talkRequestDto) {
        log.debug("Updating talk {}", id);

        TalkEntity existingTalk = talkRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Talk not found with id: " + id));

        SpeakerEntity speaker = speakerRepository.findById(talkRequestDto.getSpeakerId())
                .orElseThrow(() -> new ResourceNotFoundException("Speaker not found with id: " + talkRequestDto.getSpeakerId()));

        if (talkRequestDto.getDurationMinutes() < 15 || talkRequestDto.getDurationMinutes() > 90) {
            throw new BusinessRuleException("Talk duration must be between 15 and 90 minutes.");
        }

        if (!existingTalk.getSpeaker().getId().equals(speaker.getId())) {
            int existingTalkCounts = talkRepository.countBySpeakerId(speaker.getId());
            if (existingTalkCounts >= 3) {
                throw new BusinessRuleException("A speaker can have at most 3 talks!");
            }
        }

        talkMapper.updateEntityFromModel(talkRequestDto, existingTalk);
        existingTalk.setSpeaker(speaker);
        TalkEntity updatedTalk = talkRepository.save(existingTalk);

        log.info("Talk updated with id {}", updatedTalk.getId());
        return talkMapper.toTalk(updatedTalk);
    }

    @Transactional
    public void deleteTalk(int id) {
        TalkEntity talkEntity = talkRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Talk not found with id: " + id));

        talkRepository.delete(talkEntity);

        log.info("Talk deleted with id: {}", id);
    }

    @Transactional(readOnly = true)
    public Page<TalkResponseDto> searchTalks(
            String title,
            String room,
            Integer minDuration,
            Integer maxDuration,
            int page,
            int size,
            String sortBy,
            String direction) {
        log.debug("Searching talks with title={}, room={}, minDuration={}, maxDuration={}, page={}, size={}, sortBy={}, direction={}",
                title, room, minDuration, maxDuration, page, size, sortBy, direction);

        if (minDuration != null && maxDuration != null && minDuration > maxDuration) {
            log.warn("Invalid duration range: minDuration={} > maxDuration={}", minDuration, maxDuration);
            throw new BusinessRuleException("minDuration cannot be greater than maxDuration");
        }

        Pageable pageable = buildPageable(page, size, sortBy, direction);

        List<Specification<TalkEntity>> specs = Stream.of(
                        TalkSpecifications.titleContains(title),
                        TalkSpecifications.inRoom(room),
                        TalkSpecifications.minDuration(minDuration),
                        TalkSpecifications.maxDuration(maxDuration)
                )
                .filter(Objects::nonNull)
                .toList();

        return talkRepository.findAll(Specification.allOf(specs), pageable).map(talkMapper::toTalk);
    }

}
