package com.example.springmentorlesson21.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TalkItemDto {
    private String title;
    private String room;
    private Integer durationMinutes;
    private LocalDateTime scheduledAt;
}