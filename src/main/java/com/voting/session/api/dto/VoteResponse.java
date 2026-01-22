package com.voting.session.api.dto;

import com.voting.session.domain.entity.Vote;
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
@Schema(description = "Vote response")
public class VoteResponse {

    @Schema(description = "Vote ID", example = "1")
    private Long id;

    @Schema(description = "Voting session ID", example = "1")
    private Long votingSessionId;

    @Schema(description = "Associate CPF", example = "12345678901")
    private String associateCpf;

    @Schema(description = "Vote type", example = "YES")
    private Vote.VoteType voteType;

    @Schema(description = "Timestamp when vote was cast", example = "2026-01-21T10:30:30")
    private LocalDateTime votedAt;
}
