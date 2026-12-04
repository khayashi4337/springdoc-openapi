/*
 * Copyright 2019-2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 */

package test.org.springdoc.api.v32.app1;

import org.junit.jupiter.api.Test;
import org.springdoc.core.utils.Constants;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.beans.factory.annotation.Autowired;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Regression: with the default 3.1 output, QUERY operations must not appear
 * (the query slot only exists in OpenAPI 3.2).
 */
@SpringBootTest
@AutoConfigureMockMvc
public class SpringDocApp2Test {

	@Autowired
	MockMvc mockMvc;

	@SpringBootApplication
	static class SpringDocTestApp {

		@RestController
		@RequestMapping("/books")
		static class BooksController {

			@GetMapping
			String list() {
				return "[]";
			}

			@RequestMapping(method = RequestMethod.QUERY, consumes = MediaType.APPLICATION_JSON_VALUE)
			String search(@RequestBody String filters) {
				return "[]";
			}
		}
	}

	@Test
	void queryOperationIsNotEmittedIn31() throws Exception {
		mockMvc.perform(get(Constants.DEFAULT_API_DOCS_URL))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.openapi", is("3.1.0")))
				.andExpect(jsonPath("$.paths['/books'].get").exists())
				.andExpect(jsonPath("$.paths['/books'].query").doesNotExist());
	}
}
