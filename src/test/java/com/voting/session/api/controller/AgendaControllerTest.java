package com.voting.session.api.controller;

import com.voting.session.api.dto.AgendaRequest;
import com.voting.session.api.dto.AgendaResponse;
import com.voting.session.service.AgendaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AgendaControllerTest {

    @Mock
    private AgendaService agendaService;

    @InjectMocks
    private AgendaController agendaController;

    @Test
    void createAgenda_ShouldReturnCreated() {
        AgendaRequest request = AgendaRequest.builder()
                .title("Test Agenda")
                .description("Test Description")
                .build();

        AgendaResponse response = AgendaResponse.builder()
                .id(1L)
                .title("Test Agenda")
                .description("Test Description")
                .createdAt(LocalDateTime.now())
                .build();

        when(agendaService.createAgenda(any(AgendaRequest.class))).thenReturn(response);

        ResponseEntity<AgendaResponse> result = agendaController.createAgenda(request);

        assertNotNull(result);
        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals(1L, result.getBody().getId());
        assertEquals("Test Agenda", result.getBody().getTitle());
        verify(agendaService, times(1)).createAgenda(any(AgendaRequest.class));
    }

    @Test
    void getAgenda_ShouldReturnAgenda() {
        AgendaResponse response = AgendaResponse.builder()
                .id(1L)
                .title("Test Agenda")
                .description("Test Description")
                .createdAt(LocalDateTime.now())
                .build();

        when(agendaService.getAgenda(1L)).thenReturn(response);

        ResponseEntity<AgendaResponse> result = agendaController.getAgenda(1L);

        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals(1L, result.getBody().getId());
        assertEquals("Test Agenda", result.getBody().getTitle());
        verify(agendaService, times(1)).getAgenda(1L);
    }

    @Test
    void getAllAgendas_ShouldReturnList() {
        AgendaResponse response = AgendaResponse.builder()
                .id(1L)
                .title("Test Agenda")
                .createdAt(LocalDateTime.now())
                .build();

        when(agendaService.getAllAgendas()).thenReturn(Arrays.asList(response));

        ResponseEntity<List<AgendaResponse>> result = agendaController.getAllAgendas();

        assertNotNull(result);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals(1, result.getBody().size());
        assertEquals(1L, result.getBody().get(0).getId());
        assertEquals("Test Agenda", result.getBody().get(0).getTitle());
        verify(agendaService, times(1)).getAllAgendas();
    }
}
