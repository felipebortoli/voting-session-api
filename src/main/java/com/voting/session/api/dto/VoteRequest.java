package com.voting.session.api.dto;

import com.voting.session.domain.entity.Vote;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to cast a vote")
public class VoteRequest {

    @NotBlank(message = "Associate CPF is required")
    @Pattern(regexp = "\\d{11}", message = "CPF must contain exactly 11 digits")
    @Schema(description = "Associate CPF (11 digits)", example = "12345678901")
    private String associateCpf;

    @NotNull(message = "Vote type is required")
    @Schema(description = "Vote type (YES or NO)", example = "YES")
    private Vote.VoteType voteType;
}
