package com.voting.session.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class SessionSchedulerService {

    private final VotingSessionService votingSessionService;

    @Scheduled(fixedRate = 30000) // Run every 30 seconds
    public void checkAndCloseExpiredSessions() {
        log.debug("Running scheduled task to close expired voting sessions");
        votingSessionService.closeExpiredSessions();
    }
}
