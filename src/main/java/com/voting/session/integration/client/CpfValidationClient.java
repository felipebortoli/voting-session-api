package com.voting.session.integration.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
    name = "cpf-validation-client",
    url = "${external.cpf.validation.url}",
    configuration = CpfValidationClientConfig.class
)
public interface CpfValidationClient {

    @GetMapping("/{cpf}")
    CpfValidationResponse validateCpf(@PathVariable("cpf") String cpf);
}
