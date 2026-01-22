package com.voting.session.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Agenda response")
public class AgendaResponse {

    @Schema(description = "Agenda ID", example = "1")
    private Long id;

    @Schema(description = "Agenda title", example = "New company policy approval")
    private String title;

    @Schema(description = "Agenda description", example = "Discussion about the new remote work policy")
    private String description;

    @Schema(description = "Creation timestamp", example = "2026-01-21T10:30:00")
    private LocalDateTime createdAt;
}
