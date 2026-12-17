package com.example.BankApp;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

class EmployeeApiTest extends AbstractApiTest {
	private static String emp(String name, String email) {
		return "{\"name\":\"" + name + "\",\"role\":\"Teller\",\"email\":\"" + email + "\"}";
	}

	@Test
	void createReadUpdateDelete() throws Exception {
		long id = body(send("POST", "/Emppost", emp("Emp One", "e1@example.com")).andExpect(status().isOk())).get("emp_id").asLong();
		mvc.perform(get("/Empget")).andExpect(jsonPath("$", hasSize(1)));
		send("PUT", "/Empupdate/" + id, "{\"name\":\"Emp Uno\",\"role\":\"Manager\",\"email\":\"e1@example.com\"}")
			.andExpect(status().isOk()).andExpect(jsonPath("$.emp_id").value(id))
			.andExpect(jsonPath("$.name").value("Emp Uno")).andExpect(jsonPath("$.role").value("Manager"));
		mvc.perform(delete("/Empdelete/" + id)).andExpect(status().isOk());
		assertEquals(0, empRepo.count());
	}

	@Test
	void nestedPaymentsAreSavedAndDeletedWithEmployee() throws Exception {
		long id = body(send("POST", "/Emppost", "{\"name\":\"E\",\"role\":\"R\",\"email\":\"e@example.com\","
			+ "\"payemp\":[{\"date\":\"2026-02-02\",\"amount\":10}]}")
			.andExpect(status().isOk()).andExpect(jsonPath("$.payemp", hasSize(1)))).get("emp_id").asLong();
		assertEquals(1, payRepo.count());
		mvc.perform(delete("/Empdelete/" + id)).andExpect(status().isOk());
		assertEquals(0, payRepo.count());
	}

	@Test
	void missingIdGives404() throws Exception {
		send("PUT", "/Empupdate/999", emp("x", "x@example.com")).andExpect(status().isNotFound());
		mvc.perform(delete("/Empdelete/999")).andExpect(status().isNotFound());
	}

	@Test
	void validation() throws Exception {
		send("POST", "/Emppost", "{}").andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.fields.name").exists()).andExpect(jsonPath("$.fields.role").exists())
			.andExpect(jsonPath("$.fields.email").exists());
		send("POST", "/Emppost", emp("E", "bad")).andExpect(status().isBadRequest());
		assertEquals(0, empRepo.count());
	}

	@Test
	void searchEndpoints() throws Exception {
		send("POST", "/Emppost", emp("Emp One", "e1@example.com"));
		send("POST", "/Emppost", emp("Zed", "z@example.com"));
		mvc.perform(get("/empstarts?name=Emp")).andExpect(jsonPath("$", hasSize(1)));
		mvc.perform(get("/empends?name=ed")).andExpect(jsonPath("$[0].name").value("Zed"));
		mvc.perform(get("/empcontaindata?name=One")).andExpect(jsonPath("$", hasSize(1)));
		mvc.perform(get("/empcontaining?name=m")).andExpect(jsonPath("$[0].name").value("Emp One"));
		mvc.perform(get("/empiscontaining?name=Ze")).andExpect(jsonPath("$[0].name").value("Zed"));
		mvc.perform(get("/empnotcontain?name=Emp")).andExpect(jsonPath("$[0].name").value("Zed"));
	}
}
