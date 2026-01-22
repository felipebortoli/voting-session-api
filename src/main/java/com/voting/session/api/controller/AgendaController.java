package com.voting.session.api.controller;

import com.voting.session.api.dto.AgendaRequest;
import com.voting.session.api.dto.AgendaResponse;
import com.voting.session.service.AgendaService;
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

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/agendas")
@RequiredArgsConstructor
@Tag(name = "Agendas", description = "Endpoints for managing agendas")
public class AgendaController {

    private final AgendaService agendaService;

    @PostMapping
    @Operation(summary = "Create a new agenda", description = "Creates a new agenda for voting")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Agenda created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    public ResponseEntity<AgendaResponse> createAgenda(@Valid @RequestBody AgendaRequest request) {
        log.info("REST request to create agenda: {}", request.getTitle());
        AgendaResponse response = agendaService.createAgenda(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get agenda by ID", description = "Retrieves an agenda by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Agenda found"),
        @ApiResponse(responseCode = "404", description = "Agenda not found")
    })
    public ResponseEntity<AgendaResponse> getAgenda(@PathVariable Long id) {
        log.info("REST request to get agenda with ID: {}", id);
        AgendaResponse response = agendaService.getAgenda(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @Operation(summary = "Get all agendas", description = "Retrieves all agendas")
    @ApiResponse(responseCode = "200", description = "Agendas retrieved successfully")
    public ResponseEntity<List<AgendaResponse>> getAllAgendas() {
        log.info("REST request to get all agendas");
        List<AgendaResponse> response = agendaService.getAllAgendas();
        return ResponseEntity.ok(response);
    }
}
