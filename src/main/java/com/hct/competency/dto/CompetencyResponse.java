package com.hct.competency.dto;

import com.hct.competency.model.Competency;
import com.hct.competency.model.Level;

import java.time.LocalDateTime;

public record CompetencyResponse(
        Long id,
        String code,
        String name,
        String description,
        String area,
        Level level,
        boolean deleted,
        LocalDateTime deletedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static CompetencyResponse from(Competency c) {
        return new CompetencyResponse(c.getId(), c.getCode(), c.getName(), c.getDescription(),
                c.getArea(), c.getLevel(), c.isDeleted(), c.getDeletedAt(),
                c.getCreatedAt(), c.getUpdatedAt());
    }
}
