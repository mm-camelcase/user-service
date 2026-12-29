package com.mm.user.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.mm.user.model.User;
import com.mm.user.repository.UserRepository;

class UserServiceTests {

	private final UserRepository repository = mock(UserRepository.class);

	private final UserService service = new UserService(repository);

	@Test
	void createSavesANewRowAndReturnsItsId() {
		when(repository.save(any())).thenAnswer(call -> {
			User user = call.getArgument(0);
			assertThat(user.getId()).as("id before the save").isNull();
			user.setId(7L);
			return user;
		});

		assertThat(service.create(new UserRequest("Bob", "bob@example.com")))
				.isEqualTo(new UserResponse(7L, "Bob", "bob@example.com"));
	}

	@Test
	void findReturnsEveryField() {
		when(repository.findAll()).thenReturn(List.of(alice()));
		when(repository.findById(1L)).thenReturn(Optional.of(alice()));

		UserResponse expected = new UserResponse(1L, "Alice", "alice@example.com");
		assertThat(service.findAll()).containsExactly(expected);
		assertThat(service.findById(1L)).contains(expected);
	}

	@Test
	void updateKeepsTheIdAndChangesTheRest() {
		when(repository.findById(1L)).thenReturn(Optional.of(alice()));
		when(repository.save(any())).thenAnswer(call -> call.getArgument(0));

		assertThat(service.update(1L, new UserRequest("Alicia", "alicia@example.com")))
				.contains(new UserResponse(1L, "Alicia", "alicia@example.com"));
	}

	@Test
	void updateOfAnUnknownIdSavesNothing() {
		when(repository.findById(9L)).thenReturn(Optional.empty());

		assertThat(service.update(9L, new UserRequest("Nobody", "nobody@example.com"))).isEmpty();
		verify(repository, never()).save(any());
	}

	@Test
	void deleteSaysWhetherTheUserWasThere() {
		when(repository.existsById(1L)).thenReturn(true);

		assertThat(service.delete(1L)).isTrue();
		assertThat(service.delete(9L)).isFalse();
		verify(repository).deleteById(1L);
		verify(repository, never()).deleteById(9L);
	}

	private static User alice() {
		User user = new User();
		user.setId(1L);
		user.setName("Alice");
		user.setEmail("alice@example.com");
		return user;
	}

}
