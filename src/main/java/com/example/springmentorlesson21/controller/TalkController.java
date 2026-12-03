package com.example.springmentorlesson21.controller;

import com.example.springmentorlesson21.model.ApiError;
import com.example.springmentorlesson21.model.TalkRequestDto;
import com.example.springmentorlesson21.model.TalkResponseDto;
import com.example.springmentorlesson21.service.TalkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/talks")
@RequiredArgsConstructor
@Validated
@Tag(name = "Talks", description = "Endpoints for managing conference talks")
public class TalkController {
    private final TalkService talkService;

    @Operation(summary = "Schedule a new talk", description = "Creates a new talk for an existing speaker (max 3 talks per speaker)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TalkResponseDto saveTalk(@Valid @RequestBody TalkRequestDto talkRequestDto){
        return talkService.saveTalk(talkRequestDto);
    }

    @Operation(summary = "Get all talks (paginated)", description = "Retrieves a paginated and sorted list of talks")
    @GetMapping
    public Page<TalkResponseDto> getTalks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "title") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return talkService.getTalks(page, size, sortBy, direction);
    }

    @Operation(summary = "Get talk by ID", description = "Retrieves details of a single talk by its unique ID")
    @GetMapping("/{id}")
    public TalkResponseDto getTalkById(
            @PathVariable @Positive(message = "Id must be a positive number") int id) {
        return talkService.getTalkById(id);
    }

    @Operation(summary = "Update an existing talk", description = "Updates talk details and validates speaker limits and duration")
    @PutMapping("/{id}")
    public TalkResponseDto updateTalk(
            @PathVariable @Positive(message = "Id must be a positive number") int id,
            @Valid @RequestBody TalkRequestDto talkRequestDto) {
        return talkService.updateTalk(id, talkRequestDto);
    }

    @Operation(summary = "Delete a talk", description = "Deletes an existing talk by its ID")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) //204
    public void deleteTalk(
            @PathVariable @Positive(message = "Id must be a positive number") int id) {
        talkService.deleteTalk(id);
    }

    @Operation(summary = "Search talks with dynamic filters")
    @GetMapping("/search")
    public Page<TalkResponseDto> searchTalks(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String room,
            @RequestParam(required = false) Integer minDuration,
            @RequestParam(required = false) Integer maxDuration,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "title") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return talkService.searchTalks(title, room, minDuration, maxDuration, page, size, sortBy, direction);
    }

}
