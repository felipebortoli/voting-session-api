package com.voting.session.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Voting result")
public class VotingResultResponse {

    @Schema(description = "Agenda ID", example = "1")
    private Long agendaId;

    @Schema(description = "Agenda title", example = "New company policy approval")
    private String agendaTitle;

    @Schema(description = "Voting session ID", example = "1")
    private Long votingSessionId;

    @Schema(description = "Total number of YES votes", example = "15")
    private Long yesVotes;

    @Schema(description = "Total number of NO votes", example = "5")
    private Long noVotes;

    @Schema(description = "Total number of votes", example = "20")
    private Long totalVotes;

    @Schema(description = "Result of the voting (APPROVED or REJECTED)", example = "APPROVED")
    private String result;

    @Schema(description = "Percentage of YES votes", example = "75.0")
    private Double yesPercentage;

    @Schema(description = "Percentage of NO votes", example = "25.0")
    private Double noPercentage;
}
