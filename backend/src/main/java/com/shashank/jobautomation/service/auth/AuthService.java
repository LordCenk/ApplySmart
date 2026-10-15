package com.shashank.jobautomation.service.auth;

import com.shashank.jobautomation.constant.Role;
import com.shashank.jobautomation.dto.request.LoginRequest;
import com.shashank.jobautomation.dto.request.RegisterRequest;
import com.shashank.jobautomation.dto.response.AuthResponse;
import com.shashank.jobautomation.entity.User;
import com.shashank.jobautomation.exception.ResourceNotFoundException;
import com.shashank.jobautomation.repository.UserRepository;
import com.shashank.jobautomation.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("An account with email '" + request.getEmail() + "' already exists");
        }

        User user = User.builder()
            .fullName(request.getFullName())
            .email(request.getEmail().toLowerCase().trim())
            .password(passwordEncoder.encode(request.getPassword()))
            .phoneNumber(request.getPhoneNumber())
            .role(Role.ROLE_USER)
            .enabled(true)
            .build();

        User savedUser = userRepository.save(user);
        log.info("Registered new user with id={} and email='{}'", savedUser.getId(), savedUser.getEmail());

        String token = tokenProvider.generateTokenForEmail(savedUser.getEmail());

        return AuthResponse.builder()
            .token(token)
            .userId(savedUser.getId())
            .email(savedUser.getEmail())
            .fullName(savedUser.getFullName())
            .role(savedUser.getRole())
            .message("User registered successfully")
            .build();
    }

    public AuthResponse login(LoginRequest request) {
        String email = request.getEmail().toLowerCase().trim();
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        String token = tokenProvider.generateTokenForEmail(user.getEmail());
        log.info("User logged in successfully: email='{}'", user.getEmail());

        return AuthResponse.builder()
            .token(token)
            .userId(user.getId())
            .email(user.getEmail())
            .fullName(user.getFullName())
            .role(user.getRole())
            .message("Login successful")
            .build();
    }

    /**
     * Obtains the currently authenticated User entity.
     * If no authentication is present (e.g. initial dev testing), provisions/returns a default demo user.
     */
    @Transactional
    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            String email = auth.getName();
            return userRepository.findByEmail(email)
                .orElseGet(this::getOrCreateDemoUser);
        }
        return getOrCreateDemoUser();
    }

    private User getOrCreateDemoUser() {
        return userRepository.findByEmail("demo@applysmart.com")
            .orElseGet(() -> {
                log.info("Provisioning default demo user 'demo@applysmart.com' for local workspace...");
                User demo = User.builder()
                    .fullName("Demo Job Seeker")
                    .email("demo@applysmart.com")
                    .password(passwordEncoder.encode("ApplySmartDemo123!"))
                    .phoneNumber("+1 (555) 019-2834")
                    .role(Role.ROLE_USER)
                    .enabled(true)
                    .build();
                return userRepository.save(demo);
            });
    }
}
