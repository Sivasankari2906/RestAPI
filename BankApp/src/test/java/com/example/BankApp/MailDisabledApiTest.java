package com.example.BankApp;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.mail.javamail.JavaMailSender;

import jakarta.mail.internet.MimeMessage;

/** app.mail.enabled is false in src/test/resources/application.properties, the same as the production default. */
class MailDisabledApiTest extends AbstractApiTest {
	@MockitoBean JavaMailSender sender;

	@Test
	void mailIsForbiddenByDefaultEvenForARegisteredRecipient() throws Exception {
		send("POST", "/Custpost", CUSTOMER);
		mvc.perform(post("/mail").param("receiver", "alice@example.com").param("subject", "Hi").param("body", "x"))
			.andExpect(status().isForbidden());
		mvc.perform(post("/mail").param("receiver", "victim@example.org").param("subject", "Hi").param("body", "x"))
			.andExpect(status().isForbidden());
		verify(sender, never()).send(any(MimeMessage.class));
	}
}
