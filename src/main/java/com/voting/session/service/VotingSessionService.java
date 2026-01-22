package com.voting.session.service;

import com.voting.session.api.dto.OpenSessionRequest;
import com.voting.session.api.dto.VotingResultResponse;
import com.voting.session.api.dto.VotingSessionResponse;
import com.voting.session.domain.entity.Agenda;
import com.voting.session.domain.entity.VotingSession;
import com.voting.session.domain.repository.VoteRepository;
import com.voting.session.domain.repository.VotingSessionRepository;
import com.voting.session.exception.BusinessException;
import com.voting.session.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class VotingSessionService {

    private final VotingSessionRepository votingSessionRepository;
    private final VoteRepository voteRepository;
    private final AgendaService agendaService;
    private final KafkaProducerService kafkaProducerService;

    @Transactional
    public VotingSessionResponse openSession(Long agendaId, OpenSessionRequest request) {
        log.info("Opening voting session for agenda ID: {}", agendaId);

        // Validate agenda exists
        Agenda agenda = agendaService.findAgendaById(agendaId);

        // Check if there's already an open session for this agenda
        Optional<VotingSession> existingSession = votingSessionRepository
                .findByAgendaIdAndStatus(agendaId, VotingSession.SessionStatus.OPEN);

        if (existingSession.isPresent() && existingSession.get().isOpen()) {
            log.error("There is already an open voting session for agenda ID: {}", agendaId);
            throw new BusinessException("There is already an open voting session for this agenda");
        }

        Integer durationMinutes = (request.getDurationMinutes() != null && request.getDurationMinutes() > 0) 
                ? request.getDurationMinutes() 
                : 1;

        VotingSession session = VotingSession.builder()
                .agenda(agenda)
                .durationMinutes(durationMinutes)
                .status(VotingSession.SessionStatus.OPEN)
                .build();

        VotingSession savedSession = votingSessionRepository.save(session);
        log.info("Voting session opened successfully with ID: {} for duration: {} minutes", 
                savedSession.getId(), durationMinutes);

        return mapToResponse(savedSession);
    }

    @Transactional(readOnly = true)
    public VotingSessionResponse getSession(Long sessionId) {
        log.debug("Fetching voting session with ID: {}", sessionId);
        VotingSession session = findSessionById(sessionId);
        return mapToResponse(session);
    }

    @Transactional(readOnly = true)
    public VotingResultResponse getVotingResult(Long sessionId) {
        log.info("Getting voting result for session ID: {}", sessionId);

        VotingSession session = findSessionById(sessionId);

        Long yesVotes = voteRepository.countYesVotesBySessionId(sessionId);
        Long noVotes = voteRepository.countNoVotesBySessionId(sessionId);
        Long totalVotes = voteRepository.countByVotingSessionId(sessionId);

        String result = yesVotes > noVotes ? "APPROVED" : yesVotes < noVotes ? "REJECTED" : "TIED";

        Double yesPercentage = totalVotes > 0 ? (yesVotes * 100.0 / totalVotes) : 0.0;
        Double noPercentage = totalVotes > 0 ? (noVotes * 100.0 / totalVotes) : 0.0;

        log.info("Voting result for session {}: YES={}, NO={}, Total={}, Result={}", 
                sessionId, yesVotes, noVotes, totalVotes, result);

        return VotingResultResponse.builder()
                .agendaId(session.getAgenda().getId())
                .agendaTitle(session.getAgenda().getTitle())
                .votingSessionId(sessionId)
                .yesVotes(yesVotes)
                .noVotes(noVotes)
                .totalVotes(totalVotes)
                .result(result)
                .yesPercentage(yesPercentage)
                .noPercentage(noPercentage)
                .build();
    }

    @Transactional
    public void closeExpiredSessions() {
        log.debug("Checking for expired voting sessions");
        
        List<VotingSession> expiredSessions = votingSessionRepository.findExpiredSessions(LocalDateTime.now());
        
        if (expiredSessions.isEmpty()) {
            log.debug("No expired sessions found");
            return;
        }

        log.info("Found {} expired sessions to close", expiredSessions.size());

        for (VotingSession session : expiredSessions) {
            try {
                session.setStatus(VotingSession.SessionStatus.CLOSED);
                session.setResultSent(true);
                votingSessionRepository.save(session);

                VotingResultResponse result = getVotingResult(session.getId());
                kafkaProducerService.sendVotingResult(result);

                log.info("Closed session {} and sent result to Kafka", session.getId());
            } catch (Exception e) {
                log.error("Error closing session {}: {}", session.getId(), e.getMessage(), e);
            }
        }
    }

    public VotingSession findSessionById(Long id) {
        return votingSessionRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Voting session not found with ID: {}", id);
                    return new ResourceNotFoundException("Voting session not found with ID: " + id);
                });
    }

    private VotingSessionResponse mapToResponse(VotingSession session) {
        return VotingSessionResponse.builder()
                .id(session.getId())
                .agendaId(session.getAgenda().getId())
                .startTime(session.getStartTime())
                .endTime(session.getEndTime())
                .durationMinutes(session.getDurationMinutes())
                .status(session.getStatus())
                .isOpen(session.isOpen())
                .build();
    }
}
