package com.voting.session.service;

import com.voting.session.api.dto.AgendaRequest;
import com.voting.session.api.dto.AgendaResponse;
import com.voting.session.domain.entity.Agenda;
import com.voting.session.domain.repository.AgendaRepository;
import com.voting.session.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AgendaService {

    private final AgendaRepository agendaRepository;

    @Transactional
    public AgendaResponse createAgenda(AgendaRequest request) {
        log.info("Creating new agenda with title: {}", request.getTitle());

        Agenda agenda = Agenda.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .build();

        Agenda savedAgenda = agendaRepository.save(agenda);
        log.info("Agenda created successfully with ID: {}", savedAgenda.getId());

        return mapToResponse(savedAgenda);
    }

    @Transactional(readOnly = true)
    public AgendaResponse getAgenda(Long id) {
        log.debug("Fetching agenda with ID: {}", id);
        Agenda agenda = findAgendaById(id);
        return mapToResponse(agenda);
    }

    @Transactional(readOnly = true)
    public List<AgendaResponse> getAllAgendas() {
        log.debug("Fetching all agendas");
        return agendaRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public Agenda findAgendaById(Long id) {
        return agendaRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Agenda not found with ID: {}", id);
                    return new ResourceNotFoundException("Agenda not found with ID: " + id);
                });
    }

    private AgendaResponse mapToResponse(Agenda agenda) {
        return AgendaResponse.builder()
                .id(agenda.getId())
                .title(agenda.getTitle())
                .description(agenda.getDescription())
                .createdAt(agenda.getCreatedAt())
                .build();
    }
}
