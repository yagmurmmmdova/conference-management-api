package com.example.springmentorlesson21.controller;

import com.example.springmentorlesson21.model.*;
import com.example.springmentorlesson21.service.ConferenceService;
import com.example.springmentorlesson21.service.SpeakerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/speakers")
@RequiredArgsConstructor
@Validated
@Tag(name = "Speakers", description = "Endpoints for managing conference speakers")
public class SpeakerController {
    private final SpeakerService speakerService;
    private final ConferenceService conferenceService;

    @Operation(summary = "Register a new speaker", description = "Creates a new speaker with a unique email address")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SpeakerResponseDto saveSpeaker(@Valid @RequestBody SpeakerRequestDto speakerRequestDto) {
        return speakerService.saveSpeaker(speakerRequestDto);
    }

    @Operation(summary = "Get all speakers", description = "Retrieves a list of all registered speakers")
    @GetMapping
    public Page<SpeakerResponseDto> getSpeakers(@ParameterObject @PageableDefault(sort = "id") Pageable pageable) {
        return speakerService.getSpeakers(pageable);
    }

    @Operation(summary = "Get speaker by ID", description = "Retrieves a single speaker by their unique ID")
    @GetMapping("/{id}")
    public SpeakerResponseDto getSpeakerById(
            @PathVariable @Positive(message = "Id must be a positive number") int id) {
        return speakerService.getSpeakerById(id);
    }

    @Operation(summary = "Get talks by speaker ID", description = "Retrieves all conference talks assigned to a specific speaker")
    @GetMapping("/{id}/talks")
    public List<TalkResponseDto> getTalksBySpeakerId(
            @PathVariable("id") @Positive(message = "Id must be a positive number") int speakerId) {
        return speakerService.getTalksBySpeakerId(speakerId);
    }

    @Operation(summary = "Register a new speaker with talks")
    @PostMapping("/with-talks")
    @ResponseStatus(HttpStatus.CREATED) //201
    public SpeakerWithTalksResponseDto registerSpeakerWithTalks(
            @Valid @RequestBody SpeakerWithTalksRequestDto request) {
        return conferenceService.registerSpeakerWithTalks(request);
    }
}
