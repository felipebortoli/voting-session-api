package com.voting.session.service;

import com.voting.session.exception.BusinessException;
import com.voting.session.integration.client.CpfValidationClient;
import com.voting.session.integration.client.CpfValidationResponse;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CpfValidationService {

    private final CpfValidationClient cpfValidationClient;

    @Value("${external.cpf.validation.enabled}")
    private boolean enabled;

    public void validateCpfCanVote(String cpf) {
        if (!enabled) {
            log.debug("CPF validation is disabled, skipping validation for CPF: {}", maskCpf(cpf));
            return;
        }

        log.info("Validating CPF: {}", maskCpf(cpf));

        try {
            CpfValidationResponse response = cpfValidationClient.validateCpf(cpf);

            if (response == null || !"ABLE_TO_VOTE".equals(response.getStatus())) {
                log.warn("CPF {} is not able to vote. Status: {}", maskCpf(cpf), 
                        response != null ? response.getStatus() : "null");
                throw new BusinessException("CPF " + maskCpf(cpf) + " is not able to vote");
            }

            log.info("CPF {} is able to vote", maskCpf(cpf));
        } catch (BusinessException e) {
            throw e;
        } catch (FeignException.NotFound e) {
            log.error("CPF validation returned 404 - Invalid CPF: {}", maskCpf(cpf));
            throw new BusinessException("Invalid CPF: " + maskCpf(cpf));
        } catch (Exception e) {
            log.error("Error validating CPF {}: {}", maskCpf(cpf), e.getMessage());
            log.warn("CPF validation failed, allowing vote in degraded mode");
        }
    }

    private String maskCpf(String cpf) {
        if (cpf == null || cpf.length() < 11) {
            return "***";
        }
        return cpf.substring(0, 3) + ".***.***-" + cpf.substring(9);
    }
}
