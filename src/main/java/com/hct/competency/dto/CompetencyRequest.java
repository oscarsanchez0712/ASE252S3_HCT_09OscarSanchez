package com.hct.competency.dto;

import com.hct.competency.model.Level;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Payload used to create or update a competency")
public record CompetencyRequest(

        @Schema(example = "COMP-001")
        @NotBlank(message = "code is required")
        @Size(max = 20, message = "code must have at most 20 characters")
        String code,

        @Schema(example = "Critical Thinking")
        @NotBlank(message = "name is required")
        @Size(max = 150, message = "name must have at most 150 characters")
        String name,

        @Schema(example = "Ability to analyze information objectively and make reasoned judgments.")
        @Size(max = 500, message = "description must have at most 500 characters")
        String description,

        @Schema(example = "Cognitive Skills")
        @NotBlank(message = "area is required")
        @Size(max = 100, message = "area must have at most 100 characters")
        String area,

        @Schema(example = "INTERMEDIATE", description = "BASIC, INTERMEDIATE or ADVANCED")
        @NotNull(message = "level is required (BASIC, INTERMEDIATE, ADVANCED)")
        Level level
) {
}
