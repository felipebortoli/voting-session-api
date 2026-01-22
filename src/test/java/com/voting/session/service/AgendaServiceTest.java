package com.voting.session.service;

import com.voting.session.api.dto.AgendaRequest;
import com.voting.session.api.dto.AgendaResponse;
import com.voting.session.domain.entity.Agenda;
import com.voting.session.domain.repository.AgendaRepository;
import com.voting.session.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AgendaServiceTest {

    @Mock
    private AgendaRepository agendaRepository;

    @InjectMocks
    private AgendaService agendaService;

    private Agenda agenda;
    private AgendaRequest agendaRequest;

    @BeforeEach
    void setUp() {
        agenda = Agenda.builder()
                .id(1L)
                .title("Test Agenda")
                .description("Test Description")
                .createdAt(LocalDateTime.now())
                .build();

        agendaRequest = AgendaRequest.builder()
                .title("Test Agenda")
                .description("Test Description")
                .build();
    }

    @Test
    void createAgenda_ShouldCreateSuccessfully() {
        when(agendaRepository.save(any(Agenda.class))).thenReturn(agenda);

        AgendaResponse response = agendaService.createAgenda(agendaRequest);

        assertNotNull(response);
        assertEquals(agenda.getId(), response.getId());
        assertEquals(agenda.getTitle(), response.getTitle());
        assertEquals(agenda.getDescription(), response.getDescription());
        verify(agendaRepository, times(1)).save(any(Agenda.class));
    }

    @Test
    void getAgenda_WhenExists_ShouldReturnAgenda() {
        when(agendaRepository.findById(1L)).thenReturn(Optional.of(agenda));

        AgendaResponse response = agendaService.getAgenda(1L);

        assertNotNull(response);
        assertEquals(agenda.getId(), response.getId());
        assertEquals(agenda.getTitle(), response.getTitle());
        verify(agendaRepository, times(1)).findById(1L);
    }

    @Test
    void getAgenda_WhenNotExists_ShouldThrowException() {
        when(agendaRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> agendaService.getAgenda(1L));
        verify(agendaRepository, times(1)).findById(1L);
    }

    @Test
    void getAllAgendas_ShouldReturnAllAgendas() {
        List<Agenda> agendas = Arrays.asList(agenda);
        when(agendaRepository.findAll()).thenReturn(agendas);

        List<AgendaResponse> responses = agendaService.getAllAgendas();

        assertNotNull(responses);
        assertEquals(1, responses.size());
        verify(agendaRepository, times(1)).findAll();
    }
}
