package com.voting.session.service;

import com.voting.session.api.dto.VoteRequest;
import com.voting.session.api.dto.VoteResponse;
import com.voting.session.domain.entity.Agenda;
import com.voting.session.domain.entity.Vote;
import com.voting.session.domain.entity.VotingSession;
import com.voting.session.domain.repository.VoteRepository;
import com.voting.session.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VoteServiceTest {

    @Mock
    private VoteRepository voteRepository;

    @Mock
    private VotingSessionService votingSessionService;

    @Mock
    private CpfValidationService cpfValidationService;

    @InjectMocks
    private VoteService voteService;
    
    private static final String VALID_CPF = "12345678901";

    private VotingSession votingSession;
    private VoteRequest voteRequest;
    private Vote vote;

    @BeforeEach
    void setUp() {
        Agenda agenda = Agenda.builder()
                .id(1L)
                .title("Test Agenda")
                .build();

        votingSession = VotingSession.builder()
                .id(1L)
                .agenda(agenda)
                .startTime(LocalDateTime.now())
                .endTime(LocalDateTime.now().plusMinutes(5))
                .durationMinutes(5)
                .status(VotingSession.SessionStatus.OPEN)
                .build();

        voteRequest = VoteRequest.builder()
                .associateCpf("12345678901")
                .voteType(Vote.VoteType.YES)
                .build();

        vote = Vote.builder()
                .id(1L)
                .votingSession(votingSession)
                .associateCpf("12345678901")
                .voteType(Vote.VoteType.YES)
                .votedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void castVote_WhenSessionIsOpen_ShouldCastSuccessfully() {
        when(votingSessionService.findSessionById(1L)).thenReturn(votingSession);
        when(voteRepository.existsByVotingSessionIdAndAssociateCpf(1L, "12345678901")).thenReturn(false);
        doNothing().when(cpfValidationService).validateCpfCanVote("12345678901");
        when(voteRepository.save(any(Vote.class))).thenReturn(vote);

        VoteResponse response = voteService.castVote(1L, voteRequest);

        assertNotNull(response);
        assertEquals(vote.getId(), response.getId());
        assertEquals(vote.getVoteType(), response.getVoteType());
        verify(voteRepository, times(1)).save(any(Vote.class));
    }

    @Test
    void castVote_WhenSessionIsClosed_ShouldThrowException() {
        votingSession.setEndTime(LocalDateTime.now().minusMinutes(5));
        when(votingSessionService.findSessionById(1L)).thenReturn(votingSession);

        assertThrows(BusinessException.class, () -> voteService.castVote(1L, voteRequest));
        verify(voteRepository, never()).save(any(Vote.class));
    }

    @Test
    void castVote_WhenAssociateAlreadyVoted_ShouldThrowException() {
        when(votingSessionService.findSessionById(1L)).thenReturn(votingSession);
        when(voteRepository.existsByVotingSessionIdAndAssociateCpf(1L, "12345678901")).thenReturn(true);

        assertThrows(BusinessException.class, () -> voteService.castVote(1L, voteRequest));
        verify(voteRepository, never()).save(any(Vote.class));
    }
}
