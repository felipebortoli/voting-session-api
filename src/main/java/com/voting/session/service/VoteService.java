package com.voting.session.service;

import com.voting.session.api.dto.VoteRequest;
import com.voting.session.api.dto.VoteResponse;
import com.voting.session.domain.entity.Vote;
import com.voting.session.domain.entity.VotingSession;
import com.voting.session.domain.repository.VoteRepository;
import com.voting.session.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class VoteService {

    private final VoteRepository voteRepository;
    private final VotingSessionService votingSessionService;
    private final CpfValidationService cpfValidationService;

    @Transactional
    public VoteResponse castVote(Long sessionId, VoteRequest request) {
        log.info("Processing vote for session ID: {} from CPF: {}", 
                sessionId, maskCpf(request.getAssociateCpf()));

        VotingSession session = votingSessionService.findSessionById(sessionId);

        if (!session.isOpen()) {
            log.error("Voting session {} is closed", sessionId);
            throw new BusinessException("Voting session is closed");
        }

        if (voteRepository.existsByVotingSessionIdAndAssociateCpf(sessionId, request.getAssociateCpf())) {
            log.error("Associate with CPF {} already voted in session {}", 
                    maskCpf(request.getAssociateCpf()), sessionId);
            throw new BusinessException("Associate has already voted in this session");
        }

        cpfValidationService.validateCpfCanVote(request.getAssociateCpf());

        Vote vote = Vote.builder()
                .votingSession(session)
                .associateCpf(request.getAssociateCpf())
                .voteType(request.getVoteType())
                .build();

        Vote savedVote = voteRepository.save(vote);
        log.info("Vote registered successfully with ID: {} for session: {}", 
                savedVote.getId(), sessionId);

        return mapToResponse(savedVote);
    }

    private String maskCpf(String cpf) {
        if (cpf == null || cpf.length() < 11) {
            return "***";
        }
        return cpf.substring(0, 3) + ".***.***-" + cpf.substring(9);
    }

    private VoteResponse mapToResponse(Vote vote) {
        return VoteResponse.builder()
                .id(vote.getId())
                .votingSessionId(vote.getVotingSession().getId())
                .associateCpf(vote.getAssociateCpf())
                .voteType(vote.getVoteType())
                .votedAt(vote.getVotedAt())
                .build();
    }
}
