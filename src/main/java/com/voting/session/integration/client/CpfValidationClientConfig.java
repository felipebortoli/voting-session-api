package com.voting.session.integration.client;

import com.voting.session.exception.BusinessException;
import feign.Response;
import feign.RetryableException;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Slf4j
@Configuration
public class CpfValidationClientConfig {

    @Value("${external.cpf.validation.timeout:5000}")
    private long timeout;

    @Bean
    public feign.Request.Options requestOptions() {
        return new feign.Request.Options(
            timeout, TimeUnit.MILLISECONDS,
            timeout, TimeUnit.MILLISECONDS,
            true
        );
    }

    @Bean
    public ErrorDecoder errorDecoder() {
        return new CpfValidationErrorDecoder();
    }

    @Slf4j
    public static class CpfValidationErrorDecoder implements ErrorDecoder {

        private final ErrorDecoder defaultErrorDecoder = new Default();

        @Override
        public Exception decode(String methodKey, Response response) {
            if (response.status() == 404) {
                log.error("CPF validation returned 404 - Invalid CPF");
                return new BusinessException("Invalid CPF");
            }

            if (response.status() >= 500) {
                log.error("CPF validation service error: {}", response.status());
                return new RetryableException(
                    response.status(),
                    "CPF validation service unavailable",
                    response.request().httpMethod(),
                    (Long) null,
                    response.request()
                );
            }

            return defaultErrorDecoder.decode(methodKey, response);
        }
    }
}
