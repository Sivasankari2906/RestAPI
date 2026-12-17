package com.example.BankApp;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class AccountApiTest extends AbstractApiTest {
	private static final String ACC = "{\"accholder_name\":\"Bob\",\"acc_type\":\"CURRENT\"}";

	@Test
	void createReadUpdateDelete() throws Exception {
		long id = body(send("POST", "/Accpost", ACC).andExpect(status().isOk())).get("acc_no").asLong();
		mvc.perform(get("/Accget")).andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].accholder_name").value("Bob"));
		send("PUT", "/Accput/" + id, "{\"accholder_name\":\"Bob2\",\"acc_type\":\"SAVINGS\"}")
			.andExpect(status().isOk()).andExpect(jsonPath("$.acc_no").value(id))
			.andExpect(jsonPath("$.accholder_name").value("Bob2")).andExpect(jsonPath("$.acc_type").value("SAVINGS"));
		mvc.perform(delete("/Accdelete/" + id)).andExpect(status().isOk());
		assertEquals(0, accRepo.count());
	}

	@Test
	void nestedLoansAreSavedAndDeletedWithAccount() throws Exception {
		long id = body(send("POST", "/Accpost", "{\"accholder_name\":\"Bob\",\"acc_type\":\"CURRENT\","
			+ "\"loan\":[{\"loantype\":\"CAR\",\"amount\":10,\"interest_rate\":1}]}")
			.andExpect(status().isOk()).andExpect(jsonPath("$.loan", hasSize(1)))).get("acc_no").asLong();
		assertEquals(1, loanRepo.count());
		mvc.perform(delete("/Accdelete/" + id)).andExpect(status().isOk());
		assertEquals(0, loanRepo.count());
	}

	@Test
	void missingIdGives404() throws Exception {
		send("PUT", "/Accput/999", ACC).andExpect(status().isNotFound());
		mvc.perform(delete("/Accdelete/999")).andExpect(status().isNotFound());
	}

	@Test
	void validation() throws Exception {
		send("POST", "/Accpost", "{}").andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.fields.accholder_name").exists()).andExpect(jsonPath("$.fields.acc_type").exists());
		long id = body(send("POST", "/Accpost", ACC)).get("acc_no").asLong();
		send("PUT", "/Accput/" + id, "{\"accholder_name\":\"\",\"acc_type\":\"X\"}").andExpect(status().isBadRequest());
		assertEquals("Bob", accRepo.findById(id).orElseThrow().getAccholder_name());
	}
}
