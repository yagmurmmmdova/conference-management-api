package com.example.springmentorlesson21.service;

import com.example.springmentorlesson21.model.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ConferenceService {

    private final SpeakerService speakerService;
    private final TalkService talkService;

    @Transactional
    public SpeakerWithTalksResponseDto registerSpeakerWithTalks(SpeakerWithTalksRequestDto request) {
        log.info("Registering speaker {} with {} talks", request.getSpeaker().getEmail(), request.getTalks().size());

        SpeakerResponseDto savedSpeaker = speakerService.saveSpeaker(request.getSpeaker());

        List<TalkResponseDto> savedTalks = new ArrayList<>();
        for (TalkItemDto item : request.getTalks()) {
            TalkRequestDto talkRequest = new TalkRequestDto(
                    item.getTitle(),
                    item.getRoom(),
                    item.getDurationMinutes(),
                    savedSpeaker.getId(),
                    item.getScheduledAt()
            );
            savedTalks.add(talkService.saveTalk(talkRequest));
        }

        return new SpeakerWithTalksResponseDto(savedSpeaker, savedTalks);
    }
}