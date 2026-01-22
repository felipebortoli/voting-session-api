package com.voting.session.api.controller;

import com.voting.session.api.dto.VoteRequest;
import com.voting.session.api.dto.VoteResponse;
import com.voting.session.service.VoteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/sessions/{sessionId}/votes")
@RequiredArgsConstructor
@Tag(name = "Votes", description = "Endpoints for casting votes")
public class VoteController {

    private final VoteService voteService;

    @PostMapping
    @Operation(summary = "Cast a vote", description = "Registers a vote in a voting session")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Vote registered successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data, session closed, or already voted"),
        @ApiResponse(responseCode = "404", description = "Voting session not found")
    })
    public ResponseEntity<VoteResponse> castVote(
            @PathVariable Long sessionId,
            @Valid @RequestBody VoteRequest request) {
        log.info("REST request to cast vote in session ID: {}", sessionId);
        VoteResponse response = voteService.castVote(sessionId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
