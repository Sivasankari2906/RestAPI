package com.example.BankApp;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class LoanApiTest extends AbstractApiTest {
	private static final String LOAN = "{\"loantype\":\"HOME\",\"amount\":5000,\"interest_rate\":5}";

	@Test
	void createReadUpdateDelete() throws Exception {
		long id = body(send("POST", "/Loanpost", LOAN).andExpect(status().isOk())).get("loan_id").asLong();
		mvc.perform(get("/Loanget")).andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].amount").value(5000));
		send("PUT", "/Loanupdate/" + id, "{\"loantype\":\"CAR\",\"amount\":900,\"interest_rate\":8}")
			.andExpect(status().isOk()).andExpect(jsonPath("$.loan_id").value(id))
			.andExpect(jsonPath("$.loantype").value("CAR")).andExpect(jsonPath("$.amount").value(900))
			.andExpect(jsonPath("$.interest_rate").value(8));
		mvc.perform(delete("/Loandelete/" + id)).andExpect(status().isOk());
		assertEquals(0, loanRepo.count());
	}

	@Test
	void missingIdGives404() throws Exception {
		send("PUT", "/Loanupdate/999", LOAN).andExpect(status().isNotFound());
		mvc.perform(delete("/Loandelete/999")).andExpect(status().isNotFound());
	}

	@Test
	void validation() throws Exception {
		send("POST", "/Loanpost", "{\"loantype\":\"\",\"amount\":0,\"interest_rate\":-1}").andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.fields.loantype").exists()).andExpect(jsonPath("$.fields.amount").exists())
			.andExpect(jsonPath("$.fields.interest_rate").exists());
		send("POST", "/Loanpost", "{\"loantype\":\"X\",\"amount\":1,\"interest_rate\":101}").andExpect(status().isBadRequest());
		send("POST", "/Loanpost", "{\"loantype\":\"X\",\"amount\":\"abc\",\"interest_rate\":1}").andExpect(status().isBadRequest());
		assertEquals(0, loanRepo.count());
	}
}
