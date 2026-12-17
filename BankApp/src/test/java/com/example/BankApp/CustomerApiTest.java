package com.example.BankApp;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

import com.example.BankApp.Entity.CustEntity;

class CustomerApiTest extends AbstractApiTest {

	private long create(String name, String email) throws Exception {
		String b = "{\"name\":\"" + name + "\",\"password\":\"secret-pw-1\",\"email\":\"" + email + "\"}";
		return body(send("POST", "/Custpost", b).andExpect(status().isOk())).get("cust_id").asLong();
	}

	@Test
	void createReadUpdateDelete() throws Exception {
		long id = create("Alice", "alice@example.com");
		mvc.perform(get("/Custget")).andExpect(status().isOk())
			.andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].name").value("Alice"));
		send("PUT", "/Custupdate/" + id, "{\"name\":\"Alice B\",\"email\":\"ab@example.com\"}")
			.andExpect(status().isOk()).andExpect(jsonPath("$.cust_id").value(id))
			.andExpect(jsonPath("$.name").value("Alice B")).andExpect(jsonPath("$.email").value("ab@example.com"));
		assertEquals(1, custRepo.count());
		mvc.perform(delete("/Custdelete/" + id)).andExpect(status().isOk());
		assertEquals(0, custRepo.count());
	}

	@Test
	void nestedAccountsLoansAndPaymentsAreSavedAndDeletedWithCustomer() throws Exception {
		String b = "{\"name\":\"Alice\",\"password\":\"secret-pw-1\",\"email\":\"alice@example.com\","
			+ "\"acc\":[{\"accholder_name\":\"Alice\",\"acc_type\":\"SAVINGS\",\"loan\":[{\"loantype\":\"CAR\",\"amount\":1000,\"interest_rate\":7}]}],"
			+ "\"loan\":[{\"loantype\":\"HOME\",\"amount\":5000,\"interest_rate\":5}],"
			+ "\"pay\":[{\"date\":\"2026-01-01\",\"amount\":50}]}";
		long id = body(send("POST", "/Custpost", b).andExpect(status().isOk())
			.andExpect(jsonPath("$.acc", hasSize(1))).andExpect(jsonPath("$.acc[0].loan", hasSize(1)))
			.andExpect(jsonPath("$.loan", hasSize(1))).andExpect(jsonPath("$.pay", hasSize(1)))).get("cust_id").asLong();
		assertEquals(1, accRepo.count());
		assertEquals(2, loanRepo.count());
		assertEquals(1, payRepo.count());
		mvc.perform(delete("/Custdelete/" + id)).andExpect(status().isOk());
		assertEquals(0, accRepo.count());
		assertEquals(0, loanRepo.count());
		assertEquals(0, payRepo.count());
	}

	@Test
	void missingIdGives404OnUpdateAndDelete() throws Exception {
		send("PUT", "/Custupdate/999", "{\"name\":\"Ghost\",\"email\":\"g@example.com\"}").andExpect(status().isNotFound());
		mvc.perform(delete("/Custdelete/999")).andExpect(status().isNotFound());
		assertEquals(0, custRepo.count());
	}

	@Test
	void invalidBodyIsRejectedWith400AndFieldNames() throws Exception {
		send("POST", "/Custpost", "{}").andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.fields.name").exists()).andExpect(jsonPath("$.fields.email").exists());
		send("POST", "/Custpost", "{\"name\":\"A\",\"email\":\"not-an-email\",\"password\":\"secret-pw-1\"}")
			.andExpect(status().isBadRequest()).andExpect(jsonPath("$.fields.email").exists());
		send("POST", "/Custpost", "{\"name\":\"A\",\"email\":\"a@example.com\",\"password\":\"short\"}")
			.andExpect(status().isBadRequest()).andExpect(jsonPath("$.fields.password").exists());
		send("POST", "/Custpost", "{\"name\":\"A\",\"email\":\"a@example.com\"}").andExpect(status().isBadRequest());
		send("POST", "/Custpost", "not json").andExpect(status().isBadRequest());
		send("POST", "/Custpost", "{\"name\":\"A\",\"password\":\"secret-pw-1\",\"email\":\"a@example.com\","
			+ "\"loan\":[{\"loantype\":\"X\",\"amount\":-5,\"interest_rate\":1}]}")
			.andExpect(status().isBadRequest()).andExpect(jsonPath("$.fields['loan[0].amount']").exists());
		assertEquals(0, custRepo.count());
	}

	@Test
	void validationErrorDoesNotEchoThePassword() throws Exception {
		send("POST", "/Custpost", "{\"name\":\"\",\"email\":\"a@example.com\",\"password\":\"secret-pw-1\"}")
			.andExpect(status().isBadRequest()).andExpect(content().string(not(containsString("secret-pw-1"))));
	}

	@Test
	void passwordIsNeverReturnedAndStoredAsBCrypt() throws Exception {
		long id = create("Alice", "alice@example.com");
		mvc.perform(get("/Custget")).andExpect(content().string(not(containsString("password"))))
			.andExpect(content().string(not(containsString("secret-pw-1"))));
		mvc.perform(get("/studentpage?page=0&size=5")).andExpect(content().string(not(containsString("password"))));
		mvc.perform(get("/starts?name=Al")).andExpect(content().string(not(containsString("password"))));
		CustEntity stored = custRepo.findById(id).orElseThrow();
		assertNotEquals("secret-pw-1", stored.getPassword());
		assertTrue(stored.getPassword().startsWith("$2"), "BCrypt hash expected");
	}

	@Test
	void updateWithoutPasswordKeepsHashAndWithPasswordRehashes() throws Exception {
		long id = create("Alice", "alice@example.com");
		String before = custRepo.findById(id).orElseThrow().getPassword();
		send("PUT", "/Custupdate/" + id, "{\"name\":\"A2\",\"email\":\"alice@example.com\"}").andExpect(status().isOk());
		assertEquals(before, custRepo.findById(id).orElseThrow().getPassword());
		send("PUT", "/Custupdate/" + id, "{\"name\":\"A2\",\"email\":\"alice@example.com\",\"password\":\"another-pw-2\"}")
			.andExpect(status().isOk());
		assertNotEquals(before, custRepo.findById(id).orElseThrow().getPassword());
	}

	@Test
	void idsInRequestBodiesAreIgnored() throws Exception {
		long first = create("First", "first@example.com");
		long second = body(send("POST", "/Custpost", "{\"cust_id\":" + first + ",\"name\":\"Second\",\"password\":\"secret-pw-1\",\"email\":\"second@example.com\"}")
			.andExpect(status().isOk())).get("cust_id").asLong();
		assertNotEquals(first, second);
		assertEquals("First", custRepo.findById(first).orElseThrow().getName());
		send("PUT", "/Custupdate/" + first, "{\"cust_id\":" + second + ",\"name\":\"Renamed\",\"email\":\"first@example.com\"}")
			.andExpect(status().isOk()).andExpect(jsonPath("$.cust_id").value(first));
		assertEquals("Second", custRepo.findById(second).orElseThrow().getName());
		assertEquals(2, custRepo.count());
	}

	@Test
	void searchEndpoints() throws Exception {
		create("Alice", "alice@example.com");
		create("Bob", "bob@example.com");
		mvc.perform(get("/starts?name=Al")).andExpect(jsonPath("$", hasSize(1)));
		mvc.perform(get("/ends?name=ob")).andExpect(jsonPath("$[0].name").value("Bob"));
		mvc.perform(get("/containdata?name=lic")).andExpect(jsonPath("$", hasSize(1)));
		mvc.perform(get("/containing?name=o")).andExpect(jsonPath("$[0].name").value("Bob"));
		mvc.perform(get("/iscontaining?name=li")).andExpect(jsonPath("$[0].name").value("Alice"));
		mvc.perform(get("/notcontain?name=li")).andExpect(jsonPath("$[0].name").value("Bob"));
		mvc.perform(get("/and?name=Alice&email=alice@example.com")).andExpect(jsonPath("$", hasSize(1)));
		mvc.perform(get("/and?name=Alice&email=bob@example.com")).andExpect(jsonPath("$", hasSize(0)));
		mvc.perform(get("/or?name=Alice&email=bob@example.com")).andExpect(jsonPath("$", hasSize(2)));
		mvc.perform(get("/in?name=Alice,Bob")).andExpect(jsonPath("$", hasSize(2)));
		mvc.perform(get("/in?name=Nobody")).andExpect(jsonPath("$", hasSize(0)));
		mvc.perform(get("/starts")).andExpect(status().isBadRequest());
	}

	@Test
	void pagination() throws Exception {
		for (int i = 1; i <= 5; i++) {
			create("Cust" + i, "c" + i + "@example.com");
		}
		mvc.perform(get("/studentpage?page=0&size=2")).andExpect(status().isOk())
			.andExpect(jsonPath("$.content", hasSize(2))).andExpect(jsonPath("$.totalElements").value(5))
			.andExpect(jsonPath("$.totalPages").value(3));
		mvc.perform(get("/studentpage?page=2&size=2")).andExpect(jsonPath("$.content", hasSize(1)));
		mvc.perform(get("/studentpage?page=9&size=2")).andExpect(jsonPath("$.content", hasSize(0)));
		mvc.perform(get("/studentpage?page=-1&size=2")).andExpect(status().isBadRequest());
		mvc.perform(get("/studentpage?page=0&size=0")).andExpect(status().isBadRequest());
		mvc.perform(get("/studentpage?page=0&size=101")).andExpect(status().isBadRequest());
		mvc.perform(get("/studentpage?page=0")).andExpect(status().isBadRequest());
	}
}
