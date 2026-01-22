package com.voting.session.service;

import com.voting.session.api.dto.VotingResultResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaProducerService {

    private final KafkaTemplate<String, VotingResultResponse> kafkaTemplate;

    @Value("${kafka.topic.voting-result}")
    private String votingResultTopic;

    public void sendVotingResult(VotingResultResponse votingResult) {
        log.info("Sending voting result to Kafka topic: {} - Session ID: {}", 
                votingResultTopic, votingResult.getVotingSessionId());

        CompletableFuture<SendResult<String, VotingResultResponse>> future = 
                kafkaTemplate.send(votingResultTopic, 
                        String.valueOf(votingResult.getVotingSessionId()), 
                        votingResult);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Successfully sent voting result for session {} to topic {}. Offset: {}", 
                        votingResult.getVotingSessionId(), 
                        votingResultTopic, 
                        result.getRecordMetadata().offset());
            } else {
                log.error("Failed to send voting result for session {} to topic {}", 
                        votingResult.getVotingSessionId(), 
                        votingResultTopic, 
                        ex);
            }
        });
    }
}
