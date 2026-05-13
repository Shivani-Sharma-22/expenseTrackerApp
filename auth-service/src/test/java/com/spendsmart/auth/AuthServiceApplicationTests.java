package com.spendsmart.auth; // Package name fixed

import com.spendsmart.auth.client.CategoryClient;
import com.spendsmart.auth.config.JwtUtil;
import com.spendsmart.auth.entity.User;
import com.spendsmart.auth.repository.UserRepository;
import com.spendsmart.auth.service.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*; // Static imports for Assertions
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*; // Static imports for Mockito

@SpringBootTest
class AuthServiceApplicationTests {

	@Mock
	private UserRepository userRepository;

	@Mock
	private BCryptPasswordEncoder passwordEncoder;

	@Mock
	private JwtUtil jwtUtil;

	@Mock
	private CategoryClient categoryClient;

	@InjectMocks
	private AuthServiceImpl authService;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);
	}

	@Test
	void contextLoads() {
	}

	@Test
	void testRegister_Success() {
		User user = new User();
		user.setEmail("test@example.com");
		user.setFullName("Test User");
		user.setPasswordHash("plainPassword");

		User savedUser = new User();
		savedUser.setUserId(1L);
		savedUser.setEmail("test@example.com");

		when(userRepository.existsByEmail(anyString())).thenReturn(false);
		when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
		when(userRepository.save(any(User.class))).thenReturn(savedUser);

		User result = authService.register(user);

		assertNotNull(result);
		assertEquals("test@example.com", result.getEmail());
		verify(categoryClient, times(1)).initDefaultCategories(1L);
	}
}