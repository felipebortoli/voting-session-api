package com.voting.session.domain.repository;

import com.voting.session.domain.entity.Vote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface VoteRepository extends JpaRepository<Vote, Long> {
    
    boolean existsByVotingSessionIdAndAssociateCpf(Long votingSessionId, String associateCpf);
    
    @Query("SELECT COUNT(v) FROM Vote v WHERE v.votingSession.id = :sessionId AND v.voteType = 'YES'")
    Long countYesVotesBySessionId(@Param("sessionId") Long sessionId);
    
    @Query("SELECT COUNT(v) FROM Vote v WHERE v.votingSession.id = :sessionId AND v.voteType = 'NO'")
    Long countNoVotesBySessionId(@Param("sessionId") Long sessionId);
    
    Long countByVotingSessionId(Long votingSessionId);
}
