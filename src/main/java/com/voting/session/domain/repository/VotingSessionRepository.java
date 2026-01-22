package com.voting.session.domain.repository;

import com.voting.session.domain.entity.VotingSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface VotingSessionRepository extends JpaRepository<VotingSession, Long> {
    
    Optional<VotingSession> findByAgendaIdAndStatus(Long agendaId, VotingSession.SessionStatus status);
    
    @Query("SELECT vs FROM VotingSession vs WHERE vs.status = 'OPEN' AND vs.endTime < :now AND vs.resultSent = false")
    List<VotingSession> findExpiredSessions(LocalDateTime now);
}
