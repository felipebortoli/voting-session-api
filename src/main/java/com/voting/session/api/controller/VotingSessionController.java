package com.voting.session.api.controller;

import com.voting.session.api.dto.OpenSessionRequest;
import com.voting.session.api.dto.VotingResultResponse;
import com.voting.session.api.dto.VotingSessionResponse;
import com.voting.session.service.VotingSessionService;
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
@RequestMapping("/api/v1/agendas/{agendaId}/sessions")
@RequiredArgsConstructor
@Tag(name = "Voting Sessions", description = "Endpoints for managing voting sessions")
public class VotingSessionController {

    private final VotingSessionService votingSessionService;

    @PostMapping
    @Operation(summary = "Open voting session", description = "Opens a new voting session for an agenda")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Voting session opened successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data or session already open"),
        @ApiResponse(responseCode = "404", description = "Agenda not found")
    })
    public ResponseEntity<VotingSessionResponse> openSession(
            @PathVariable Long agendaId,
            @Valid @RequestBody(required = false) OpenSessionRequest request) {
        log.info("REST request to open voting session for agenda ID: {}", agendaId);
        
        if (request == null) {
            request = new OpenSessionRequest();
        }
        
        VotingSessionResponse response = votingSessionService.openSession(agendaId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{sessionId}")
    @Operation(summary = "Get voting session", description = "Retrieves a voting session by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Voting session found"),
        @ApiResponse(responseCode = "404", description = "Voting session not found")
    })
    public ResponseEntity<VotingSessionResponse> getSession(
            @PathVariable Long agendaId,
            @PathVariable Long sessionId) {
        log.info("REST request to get voting session with ID: {}", sessionId);
        VotingSessionResponse response = votingSessionService.getSession(sessionId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{sessionId}/result")
    @Operation(summary = "Get voting result", description = "Retrieves the result of a voting session")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Voting result retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "Voting session not found")
    })
    public ResponseEntity<VotingResultResponse> getVotingResult(
            @PathVariable Long agendaId,
            @PathVariable Long sessionId) {
        log.info("REST request to get voting result for session ID: {}", sessionId);
        VotingResultResponse response = votingSessionService.getVotingResult(sessionId);
        return ResponseEntity.ok(response);
    }
}
