package com.polycafe.api.service;

import com.polycafe.api.dto.request.RegisterRequest;
import com.polycafe.api.dto.request.LoginRequest;
import com.polycafe.api.dto.response.AuthResponse;
import com.polycafe.api.entity.Role;
import com.polycafe.api.entity.User;
import com.polycafe.api.repository.UserRepository;
import com.polycafe.api.security.CustomUserDetails;
import com.polycafe.api.security.JwtUtils;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    public AuthService(UserRepository userRepository, 
                       PasswordEncoder passwordEncoder, 
                       AuthenticationManager authenticationManager, 
                       JwtUtils jwtUtils) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
    }

    public AuthResponse login(LoginRequest request) {
        String email = request.getEmail() != null ? request.getEmail().trim().toLowerCase() : "";
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, request.getPassword())
            );

            String jwt = jwtUtils.generateJwtToken(authentication);
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

            // Lấy avatarUrl từ DB
            User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);

            return AuthResponse.builder()
                    .token(jwt)
                    .id(userDetails.getId())
                    .email(userDetails.getUsername())
                    .fullName(userDetails.getFullName())
                    .role(userDetails.getAuthorities().iterator().next().getAuthority().replace("ROLE_", ""))
                    .avatarUrl(user != null ? user.getAvatarUrl() : null)
                    .build();
        } catch (Exception e) {
            throw e;
        }
    }

    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new RuntimeException("Email này đã được sử dụng!");
        }

        User user = User.builder()
                .email(normalizedEmail)
                .fullName(request.getFullName().trim())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .role(Role.USER)
                .isActive(true)
                .build();

        user = userRepository.save(user);

        // Auto login after register
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword())
        );
        String jwt = jwtUtils.generateJwtToken(authentication);

        return AuthResponse.builder()
                .token(jwt)
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole().name())
                .build();
    }

    public boolean checkEmailExists(String email) {
        return userRepository.existsByEmail(email.trim().toLowerCase());
    }

    public void resetPassword(String email, String newPassword) {
        User user = userRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản với email này."));
        
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
}
