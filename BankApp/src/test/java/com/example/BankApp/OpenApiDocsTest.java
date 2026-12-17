package com.example.BankApp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import com.fasterxml.jackson.databind.JsonNode;

/** Regression: springdoc must be compatible with the Spring Boot version, otherwise /v3/api-docs returns 500. */
class OpenApiDocsTest extends AbstractApiTest {

	@Test
	void apiDocsReturns200AndListsEveryController() throws Exception {
		MvcResult result = mvc.perform(MockMvcRequestBuilders.get("/v3/api-docs").accept(MediaType.APPLICATION_JSON))
				.andReturn();
		assertEquals(200, result.getResponse().getStatus());

		JsonNode paths = json.readTree(result.getResponse().getContentAsString()).get("paths");
		assertTrue(paths != null && paths.size() > 0, "paths must not be empty");
		List<String> names = new ArrayList<>();
		paths.fieldNames().forEachRemaining(names::add);
		for (String controller : List.of("/Custget", "/Accget", "/Empget", "/Loanget", "/Payget")) {
			assertTrue(names.stream().anyMatch(p -> p.equals(controller)),
					"no path for " + controller + " in " + names);
		}
	}
}
