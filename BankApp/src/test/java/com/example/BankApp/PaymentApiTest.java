package com.example.BankApp;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class PaymentApiTest extends AbstractApiTest {
	private static final String PAY = "{\"date\":\"2026-01-01\",\"amount\":50}";

	@Test
	void createReadUpdateDelete() throws Exception {
		long id = body(send("POST", "/Paypost", PAY).andExpect(status().isOk())).get("payment_no").asLong();
		mvc.perform(get("/Payget")).andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].date").value("2026-01-01"));
		send("PUT", "/Payupdate/" + id, "{\"date\":\"2026-03-04\",\"amount\":75}")
			.andExpect(status().isOk()).andExpect(jsonPath("$.payment_no").value(id))
			.andExpect(jsonPath("$.date").value("2026-03-04")).andExpect(jsonPath("$.amount").value(75));
		mvc.perform(delete("/Paydelete/" + id)).andExpect(status().isOk());
		assertEquals(0, payRepo.count());
	}

	@Test
	void missingIdGives404() throws Exception {
		send("PUT", "/Payupdate/999", PAY).andExpect(status().isNotFound());
		mvc.perform(delete("/Paydelete/999")).andExpect(status().isNotFound());
	}

	@Test
	void validation() throws Exception {
		send("POST", "/Paypost", "{\"date\":\"nonsense\",\"amount\":-5}").andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.fields.date").exists()).andExpect(jsonPath("$.fields.amount").exists());
		send("POST", "/Paypost", "{}").andExpect(status().isBadRequest());
		assertEquals(0, payRepo.count());
	}
}
