package com.voting.session.api.dto;

import com.voting.session.domain.entity.VotingSession;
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
@Schema(description = "Voting session response")
public class VotingSessionResponse {

    @Schema(description = "Session ID", example = "1")
    private Long id;

    @Schema(description = "Agenda ID", example = "1")
    private Long agendaId;

    @Schema(description = "Session start time", example = "2026-01-21T10:30:00")
    private LocalDateTime startTime;

    @Schema(description = "Session end time", example = "2026-01-21T10:31:00")
    private LocalDateTime endTime;

    @Schema(description = "Session duration in minutes", example = "1")
    private Integer durationMinutes;

    @Schema(description = "Session status", example = "OPEN")
    private VotingSession.SessionStatus status;

    @Schema(description = "Indicates if session is currently open for voting", example = "true")
    private Boolean isOpen;
}
