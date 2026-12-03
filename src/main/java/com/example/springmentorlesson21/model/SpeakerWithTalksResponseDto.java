package com.example.springmentorlesson21.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public class SpeakerWithTalksResponseDto {
    private SpeakerResponseDto speaker;
    private List<TalkResponseDto> talks;
}