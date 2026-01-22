package com.voting.session;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.TestPropertySource;
import com.voting.session.integration.client.CpfValidationClient;
import com.voting.session.integration.client.CpfValidationResponse;

import static org.mockito.Mockito.mock;

@SpringBootTest
@TestPropertySource(properties = {
	"external.cpf.validation.enabled=false"
})
class VotingSessionApiApplicationTests {

	@Test
	void contextLoads() {
	}

	@Configuration
	static class TestConfig {
		@Bean
		public CpfValidationClient cpfValidationClient() {
			return mock(CpfValidationClient.class);
		}
	}

}
