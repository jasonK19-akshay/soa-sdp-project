package com.klef.ms.sdp.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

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

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private UserRepository repository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public UserResponse registerUser(
            RegisterRequest request) {

        if (repository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException(
                    "Email already exists"
            );
        }

        if (repository.existsByContact(request.getContact())) {
            throw new IllegalArgumentException(
                    "Contact number already exists"
            );
        }

        Role userRole;

        try {

            userRole = Role.valueOf(
                    request.getRole()
                            .trim()
                            .toUpperCase()
            );

        } catch (Exception e) {

            throw new IllegalArgumentException(
                    "Role must be one of ADMIN, MANAGER, USER"
            );
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(
                        passwordEncoder.encode(
                                request.getPassword()
                        )
                )
                .contact(request.getContact())
                .role(userRole)
                .build();

        User savedUser = repository.save(user);

        return mapToResponse(savedUser);
    }

    @Override
    public LoginResponse login(LoginRequest request) {

        User user =
                repository.findByEmail(request.getEmail())
                        .filter(
                            foundUser ->
                                passwordEncoder.matches(
                                    request.getPassword(),
                                    foundUser.getPassword()
                                )
                        )
                        .orElseThrow(
                            () ->
                                new UnauthorizedException(
                                    "Invalid Email or Password"
                                )
                        );

        UserDetails userDetails =
                loadUserByUsername(user.getEmail());

        String token =
                jwtUtil.generateToken(userDetails);

        return LoginResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .token(token)
                .build();
    }

    @Override
    public List<UserResponse> getAllUsers() {

        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public UserResponse getUserById(Long id) {

        User user =
                repository.findById(id)
                        .orElseThrow(
                            () ->
                                new ResourceNotFoundException(
                                    "User not found with id : "
                                            + id
                                )
                        );

        return mapToResponse(user);
    }

    @Override
    public UserResponse updateUser(
            Long id,
            RegisterRequest request) {

        User user =
                repository.findById(id)
                        .orElseThrow(
                            () ->
                                new ResourceNotFoundException(
                                    "User not found with id : "
                                            + id
                                )
                        );

        Role userRole;

        try {

            userRole =
                    Role.valueOf(
                        request.getRole()
                            .trim()
                            .toUpperCase()
                    );

        } catch (Exception e) {

            throw new IllegalArgumentException(
                    "Role must be one of ADMIN, MANAGER, USER"
            );
        }

        if (!user.getEmail().equals(request.getEmail())
                && repository.existsByEmail(
                        request.getEmail())) {

            throw new IllegalArgumentException(
                    "Email already exists"
            );
        }

        if (!user.getContact().equals(request.getContact())
                && repository.existsByContact(
                        request.getContact())) {

            throw new IllegalArgumentException(
                    "Contact number already exists"
            );
        }

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(
                passwordEncoder.encode(
                        request.getPassword()
                )
        );
        user.setContact(request.getContact());
        user.setRole(userRole);

        User updatedUser =
                repository.save(user);

        return mapToResponse(updatedUser);
    }

    @Override
    public void deleteUser(Long id) {

        User user =
                repository.findById(id)
                        .orElseThrow(
                            () ->
                                new ResourceNotFoundException(
                                    "User not found with id : "
                                            + id
                                )
                        );

        repository.delete(user);
    }

    private UserResponse mapToResponse(
            User user) {

        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .contact(user.getContact())
                .role(user.getRole().name())
                .build();
    }

    @Override
    public UserDetails loadUserByUsername(
            String username) {

        User user =
                repository.findByEmail(username)
                        .orElseThrow(
                            () ->
                                new UsernameNotFoundException(
                                    "User not found with email: "
                                            + username
                                )
                        );

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities(
                    new SimpleGrantedAuthority(
                        "ROLE_" + user.getRole().name()
                    )
                )
                .build();
    }

}