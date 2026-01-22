package com.voting.session.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to open a voting session")
public class OpenSessionRequest {

    @Min(value = 1, message = "Duration must be at least 1 minute")
    @Schema(description = "Session duration in minutes (default: 1)", example = "5")
    private Integer durationMinutes;
}
