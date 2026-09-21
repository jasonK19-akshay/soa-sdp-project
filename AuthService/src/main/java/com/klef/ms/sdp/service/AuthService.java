package com.klef.ms.sdp.service;

import java.util.List;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import com.klef.ms.sdp.dto.LoginRequest;
import com.klef.ms.sdp.dto.LoginResponse;
import com.klef.ms.sdp.dto.RegisterRequest;
import com.klef.ms.sdp.dto.UserResponse;

public interface AuthService extends UserDetailsService {

    UserResponse registerUser(RegisterRequest request);

    LoginResponse login(LoginRequest request);

    List<UserResponse> getAllUsers();

    UserResponse getUserById(Long id);

    UserResponse updateUser(Long id, RegisterRequest request);

    void deleteUser(Long id);

    @Override
    UserDetails loadUserByUsername(String username);

}