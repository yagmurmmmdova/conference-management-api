package com.example.springmentorlesson21.specification;

import com.example.springmentorlesson21.entity.TalkEntity;
import org.springframework.data.jpa.domain.Specification;

public class TalkSpecifications {

    private TalkSpecifications() {
    }

    public static Specification<TalkEntity> titleContains(String title) {
        if (title == null || title.isBlank()) {
            return null;
        }
        return (root, query, cb) ->
                cb.like(cb.lower(root.get("title")), "%" + title.trim().toLowerCase() + "%");
    }

    public static Specification<TalkEntity> inRoom(String room) {
        if (room == null || room.isBlank()) {
            return null;
        }
        return (root, query, cb) ->
                cb.equal(cb.lower(root.get("room")), room.trim().toLowerCase());
    }

    public static Specification<TalkEntity> minDuration(Integer minDuration) {
        if (minDuration == null) {
            return null;
        }
        return (root, query, cb) ->
                cb.greaterThanOrEqualTo(root.get("durationMinutes"), minDuration);
    }

    public static Specification<TalkEntity> maxDuration(Integer maxDuration) {
        if (maxDuration == null) {
            return null;
        }
        return (root, query, cb) ->
                cb.lessThanOrEqualTo(root.get("durationMinutes"), maxDuration);
    }
}