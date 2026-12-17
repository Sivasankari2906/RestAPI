package com.example.BankApp;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import com.example.BankApp.Repo.AccRepo;
import com.example.BankApp.Repo.CustRepo;
import com.example.BankApp.Repo.EmpRepo;
import com.example.BankApp.Repo.LoanRepo;
import com.example.BankApp.Repo.PaymentRepo;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
abstract class AbstractApiTest {
	@Autowired protected MockMvc mvc;
	@Autowired protected ObjectMapper json;
	@Autowired protected CustRepo custRepo;
	@Autowired protected AccRepo accRepo;
	@Autowired protected EmpRepo empRepo;
	@Autowired protected LoanRepo loanRepo;
	@Autowired protected PaymentRepo payRepo;

	@BeforeEach
	void cleanDatabase() {
		custRepo.deleteAll();
		empRepo.deleteAll();
		accRepo.deleteAll();
		loanRepo.deleteAll();
		payRepo.deleteAll();
	}

	protected ResultActions send(String method, String url, String body) throws Exception {
		var req = switch (method) {
			case "POST" -> MockMvcRequestBuilders.post(url);
			case "PUT" -> MockMvcRequestBuilders.put(url);
			default -> throw new IllegalArgumentException(method);
		};
		return mvc.perform(req.contentType(MediaType.APPLICATION_JSON).content(body));
	}

	protected JsonNode body(ResultActions r) throws Exception {
		return json.readTree(r.andReturn().getResponse().getContentAsString());
	}

	protected static final String CUSTOMER = "{\"name\":\"Alice\",\"password\":\"secret-pw-1\",\"email\":\"alice@example.com\"}";
}
