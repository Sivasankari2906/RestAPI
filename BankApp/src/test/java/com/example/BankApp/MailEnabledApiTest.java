package com.example.BankApp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;

@TestPropertySource(properties = "app.mail.enabled=true")
class MailEnabledApiTest extends AbstractApiTest {
	@MockitoBean JavaMailSender sender;
	@Autowired com.example.BankApp.Repo.CustRepo customers;

	@BeforeEach
	void mailSetup() throws Exception {
		reset(sender);
		when(sender.createMimeMessage()).thenAnswer(i -> new MimeMessage((Session) null));
		send("POST", "/Custpost", CUSTOMER);
		send("POST", "/Emppost", "{\"name\":\"E\",\"role\":\"R\",\"email\":\"emp@example.com\"}");
	}

	private org.springframework.test.web.servlet.ResultActions mail(String to, String subject, String body) throws Exception {
		return mvc.perform(post("/mail").param("receiver", to).param("subject", subject).param("body", body));
	}

	@Test
	void sendsToRegisteredCustomerAndEmployee() throws Exception {
		mail("alice@example.com", "Hi", "Hello").andExpect(status().isOk()).andExpect(content().string("Email send successfully"));
		mail("EMP@example.com", "Hi", "Hello").andExpect(status().isOk());
		ArgumentCaptor<MimeMessage> sent = ArgumentCaptor.forClass(MimeMessage.class);
		verify(sender, org.mockito.Mockito.times(2)).send(sent.capture());
		assertEquals("alice@example.com", sent.getAllValues().get(0).getAllRecipients()[0].toString());
	}

	@Test
	void sendingDoesNotCreateExtraCustomerRows() throws Exception {
		mail("alice@example.com", "Hi", "Hello").andExpect(status().isOk());
		assertEquals(1, customers.count());
	}

	@Test
	void rejectsUnknownRecipient() throws Exception {
		mail("victim@example.org", "Hi", "spam").andExpect(status().isBadRequest());
		verify(sender, never()).send(any(MimeMessage.class));
	}

	@Test
	void rejectsBlankOversizedAndHeaderInjectionInputs() throws Exception {
		mail("alice@example.com", "", "x").andExpect(status().isBadRequest());
		mail("alice@example.com", "Hi", " ").andExpect(status().isBadRequest());
		mail("alice@example.com", "x".repeat(201), "x").andExpect(status().isBadRequest());
		mail("alice@example.com", "Hi", "x".repeat(5001)).andExpect(status().isBadRequest());
		mail("alice@example.com", "Hi\r\nBcc: victim@example.org", "x").andExpect(status().isBadRequest());
		mail("alice@example.com\r\nBcc: victim@example.org", "Hi", "x").andExpect(status().isBadRequest());
		mvc.perform(post("/mail").param("receiver", "alice@example.com")).andExpect(status().isBadRequest());
		verify(sender, never()).send(any(MimeMessage.class));
	}

	@Test
	void smtpFailureIs502WithoutLeakingDetails() throws Exception {
		org.mockito.Mockito.doThrow(new MailSendException("smtp host secret detail")).when(sender).send(any(MimeMessage.class));
		mail("alice@example.com", "Hi", "x").andExpect(status().isBadGateway())
			.andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("secret detail"))));
	}
}
