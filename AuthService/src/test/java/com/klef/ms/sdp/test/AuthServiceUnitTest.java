package com.klef.ms.sdp.test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.klef.ms.sdp.dto.LoginRequest;
import com.klef.ms.sdp.dto.LoginResponse;
import com.klef.ms.sdp.dto.RegisterRequest;
import com.klef.ms.sdp.dto.UserResponse;
import com.klef.ms.sdp.entity.Role;
import com.klef.ms.sdp.entity.User;
import com.klef.ms.sdp.exception.ResourceNotFoundException;
import com.klef.ms.sdp.exception.UnauthorizedException;
import com.klef.ms.sdp.repository.UserRepository;
import com.klef.ms.sdp.security.JwtUtil;
import com.klef.ms.sdp.service.AuthServiceImpl;

@ExtendWith(MockitoExtension.class)
class AuthServiceUnitTest {

    @Mock
    private UserRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthServiceImpl service;

    private User admin;

    @BeforeEach
    void setUp() {

        admin = User.builder()
                .id(1L)
                .name("Admin")
                .email("admin@gmail.com")
                .password("encodedPassword")
                .contact("9876543210")
                .role(Role.ADMIN)
                .build();
    }

    // =========================================================
    // TEST CASE 1
    // USER REGISTRATION
    // =========================================================

    @Test
    void testRegisterUserSuccess() {

        RegisterRequest request = new RegisterRequest();

        request.setName("Likhitha");
        request.setEmail("likhitha@gmail.com");
        request.setPassword("password123");
        request.setContact("9876543211");
        request.setRole("USER");

        when(repository.existsByEmail(
                request.getEmail()))
                .thenReturn(false);

        when(repository.existsByContact(
                request.getContact()))
                .thenReturn(false);

        when(passwordEncoder.encode(
                request.getPassword()))
                .thenReturn("encodedPassword");

        when(repository.save(any(User.class)))
                .thenAnswer(invocation -> {

                    User user =
                            invocation.getArgument(0);

                    user.setId(2L);

                    return user;
                });

        UserResponse response =
                service.registerUser(request);

        assertNotNull(response);

        assertEquals(
                "likhitha@gmail.com",
                response.getEmail());

        assertEquals(
                "USER",
                response.getRole());

        assertEquals(
                2L,
                response.getId());

        verify(repository)
                .save(any(User.class));

        System.out.println(
                "TC-1 PASSED : USER REGISTERED");
    }

    // =========================================================
    // TEST CASE 2
    // DUPLICATE EMAIL
    // =========================================================

    @Test
    void testRegisterDuplicateEmail() {

        RegisterRequest request =
                new RegisterRequest();

        request.setName("Admin");
        request.setEmail("admin@gmail.com");
        request.setPassword("admin123");
        request.setContact("9876543210");
        request.setRole("ADMIN");

        when(repository.existsByEmail(
                request.getEmail()))
                .thenReturn(true);

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () ->
                                service.registerUser(
                                        request));

        assertEquals(
                "Email already exists",
                exception.getMessage());

        verify(
                repository,
                never())
                .save(any(User.class));

        System.out.println(
                "TC-2 PASSED : DUPLICATE EMAIL REJECTED");
    }

    // =========================================================
    // TEST CASE 3
    // VALID LOGIN + JWT
    // =========================================================

    @Test
    void testLoginSuccessGeneratesJWT() {

        LoginRequest request =
                LoginRequest.builder()
                        .email("admin@gmail.com")
                        .password("admin123")
                        .build();

        when(repository.findByEmail(
                "admin@gmail.com"))
                .thenReturn(
                        Optional.of(admin));

        when(passwordEncoder.matches(
                "admin123",
                "encodedPassword"))
                .thenReturn(true);

        when(jwtUtil.generateToken(admin))
                .thenReturn(
                        "sample-jwt-token");

        LoginResponse response =
                service.login(request);

        assertNotNull(response);

        assertEquals(
                "admin@gmail.com",
                response.getEmail());

        assertEquals(
                "ADMIN",
                response.getRole());

        assertEquals(
                "sample-jwt-token",
                response.getToken());

        assertFalse(
                response.getToken().isBlank());

        System.out.println(
                "TC-3 PASSED : LOGIN → JWT GENERATED");
    }

    // =========================================================
    // TEST CASE 4
    // INVALID PASSWORD
    // =========================================================

    @Test
    void testLoginInvalidPassword() {

        LoginRequest request =
                LoginRequest.builder()
                        .email("admin@gmail.com")
                        .password("wrongPassword")
                        .build();

        when(repository.findByEmail(
                request.getEmail()))
                .thenReturn(
                        Optional.of(admin));

        when(passwordEncoder.matches(
                "wrongPassword",
                "encodedPassword"))
                .thenReturn(false);

        assertThrows(
                UnauthorizedException.class,
                () -> service.login(request));

        verify(
                jwtUtil,
                never())
                .generateToken(
                        any(User.class));

        System.out.println(
                "TC-4 PASSED : INVALID LOGIN REJECTED");
    }

    // =========================================================
    // TEST CASE 5
    // DISPLAY ALL USERS
    // =========================================================

    @Test
    void testGetAllUsers() {

        User student =
                User.builder()
                        .id(2L)
                        .name("Student")
                        .email("student@gmail.com")
                        .password("encoded")
                        .contact("9123456789")
                        .role(Role.USER)
                        .build();

        when(repository.findAll())
                .thenReturn(
                        List.of(
                                admin,
                                student));

        List<UserResponse> users =
                service.getAllUsers();

        assertNotNull(users);

        assertEquals(
                2,
                users.size());

        assertEquals(
                "ADMIN",
                users.get(0).getRole());

        assertEquals(
                "USER",
                users.get(1).getRole());

        System.out.println(
                "TC-5 PASSED : DISPLAY ALL USERS");
    }

    // =========================================================
    // TEST CASE 6
    // INVALID USER ID
    // =========================================================

    @Test
    void testGetUserByInvalidId() {

        when(repository.findById(999L))
                .thenReturn(
                        Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () ->
                        service.getUserById(
                                999L));

        System.out.println(
                "TC-6 PASSED : INVALID USER ID");
    }

    // =========================================================
    // TEST CASE 7
    // DELETE USER
    // =========================================================

    @Test
    void testDeleteUser() {

        when(repository.findById(1L))
                .thenReturn(
                        Optional.of(admin));

        service.deleteUser(1L);

        verify(repository)
                .delete(admin);

        System.out.println(
                "TC-7 PASSED : USER DELETED");
    }
}