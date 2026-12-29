package com.mm.user.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.aMapWithSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.mm.user.config.TestSecurityConfig;
import com.mm.user.model.User;
import com.mm.user.repository.UserRepository;

/**
 * The HTTP behaviour of the API, down to the database. The requests skip the security filters and
 * run as an editor, so the result does not depend on which profile is open.
 */
@SpringBootTest
@Import(TestSecurityConfig.class)
class UserControllerTests {

	@Autowired
	private WebApplicationContext context;

	@Autowired
	private UserRepository repository;

	private MockMvc mvc;

	private Long existingId;

	@BeforeEach
	void setUp() {
		mvc = MockMvcBuilders.webAppContextSetup(context).build();
		SecurityContextHolder.getContext()
				.setAuthentication(new TestingAuthenticationToken("editor", "n/a", "ROLE_api-editor"));

		repository.deleteAll();
		User existing = new User();
		existing.setName("Alice");
		existing.setEmail("alice@example.com");
		existingId = repository.save(existing).getId();
	}

	@AfterEach
	void tearDown() {
		SecurityContextHolder.clearContext();
	}

	@Test
	void createWithTheIdOfAnExistingUserDoesNotOverwriteIt() throws Exception {
		mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
				.content("{\"id\": " + existingId + ", \"name\": \"Mallory\", \"email\": \"mallory@example.com\"}"))
				.andExpect(status().isOk());

		assertThat(repository.findById(existingId).orElseThrow().getName()).isEqualTo("Alice");
		assertThat(repository.findAll()).extracting(User::getName).containsExactlyInAnyOrder("Alice", "Mallory");
	}

	@Test
	void createReturnsTheNewUser() throws Exception {
		mvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\": \"Bob\", \"email\": \"bob@example.com\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", aMapWithSize(3)))
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.name").value("Bob"))
				.andExpect(jsonPath("$.email").value("bob@example.com"));
	}

	@Test
	void listReturnsIdNameAndEmail() throws Exception {
		mvc.perform(get("/api/users"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0]", aMapWithSize(3)))
				.andExpect(jsonPath("$[0].id").value(existingId))
				.andExpect(jsonPath("$[0].name").value("Alice"))
				.andExpect(jsonPath("$[0].email").value("alice@example.com"));
	}

	@Test
	void updateChangesTheUserInThePath() throws Exception {
		mvc.perform(put("/api/users/{id}", existingId).contentType(MediaType.APPLICATION_JSON)
				.content("{\"id\": 999, \"name\": \"Alicia\", \"email\": \"alicia@example.com\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(existingId))
				.andExpect(jsonPath("$.name").value("Alicia"));

		assertThat(repository.findById(existingId).orElseThrow().getEmail()).isEqualTo("alicia@example.com");
	}

	@Test
	void deleteRemovesTheUser() throws Exception {
		mvc.perform(delete("/api/users/{id}", existingId)).andExpect(status().isOk());

		assertThat(repository.existsById(existingId)).isFalse();
	}

	@Test
	void unknownIdIsNotFound() throws Exception {
		long unknown = existingId + 1000;

		mvc.perform(get("/api/users/{id}", unknown)).andExpect(status().isNotFound());
		mvc.perform(put("/api/users/{id}", unknown).contentType(MediaType.APPLICATION_JSON).content("{}"))
				.andExpect(status().isNotFound());
		mvc.perform(delete("/api/users/{id}", unknown)).andExpect(status().isNotFound());
	}

}
