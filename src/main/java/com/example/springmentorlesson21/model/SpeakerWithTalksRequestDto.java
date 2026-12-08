package com.example.springmentorlesson21.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SpeakerWithTalksRequestDto {

    @NotNull(message = "Speaker details are required")
    @Valid
    private SpeakerRequestDto speaker;

    @NotEmpty(message = "At least one talk is required")
    private List<TalkItemDto> talks;
}