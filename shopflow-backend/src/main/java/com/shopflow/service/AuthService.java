package com.shopflow.service;

import com.shopflow.dto.request.LoginRequest;
import com.shopflow.dto.request.RegisterRequest;
import com.shopflow.dto.response.AuthResponse;
import com.shopflow.dto.response.UserResponse;
import com.shopflow.entity.SellerProfile;
import com.shopflow.entity.User;
import com.shopflow.entity.enums.Role;
import com.shopflow.exception.BadRequestException;
import com.shopflow.repository.SellerProfileRepository;
import com.shopflow.repository.UserRepository;
import com.shopflow.security.JwtService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;   // ⭐ CORRECTION ICI
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final SellerProfileRepository sellerProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    // ================= REGISTER =================
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        log.info("Register attempt for: {}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("Email already exists: {}", request.getEmail());
            throw new BadRequestException("Email déjà utilisé");
        }

        User user = User.builder()
                .email(request.getEmail())
                .motDePasse(passwordEncoder.encode(request.getPassword()))
                .prenom(request.getPrenom())
                .nom(request.getNom())
                .role(request.getRole())
                .actif(true)
                .build();

        userRepository.save(user);
        log.info("User saved: {} id={}", user.getEmail(), user.getId());

        // création profil vendeur si SELLER
        if (request.getRole() == Role.SELLER && request.getNomBoutique() != null) {
            SellerProfile profile = SellerProfile.builder()
                    .user(user)
                    .nomBoutique(request.getNomBoutique())
                    .description(request.getDescriptionBoutique())
                    .build();
            sellerProfileRepository.save(profile);
        }

        String accessToken = jwtService.generateToken(user.getEmail());
        String refreshToken = jwtService.generateRefreshToken(user.getEmail());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .email(user.getEmail())
                .role(user.getRole().name())
                .id(user.getId())
                .prenom(user.getPrenom())
                .nom(user.getNom())
                .build();
    }

    // ================= LOGIN =================
    public AuthResponse login(LoginRequest request) {
        log.info("Login attempt for: {}", request.getEmail());

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );
            log.info("Authentication successful for: {}", request.getEmail());

        } catch (AuthenticationException e) {   // ⭐ fonctionne maintenant
            log.error("Authentication failed for: {} - {}", request.getEmail(), e.getMessage());
            throw new BadRequestException("Email ou mot de passe incorrect");
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    log.error("User not found after auth: {}", request.getEmail());
                    return new UsernameNotFoundException("Utilisateur non trouvé");
                });

        if (!user.getActif()) {
            log.warn("User inactive: {}", request.getEmail());
            throw new BadRequestException("Compte désactivé");
        }

        String accessToken = jwtService.generateToken(user.getEmail());
        String refreshToken = jwtService.generateRefreshToken(user.getEmail());

        log.info("Login SUCCESS for: {}", user.getEmail());

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .email(user.getEmail())
                .role(user.getRole().name())
                .id(user.getId())
                .prenom(user.getPrenom())
                .nom(user.getNom())
                .build();
    }

    // ================= CURRENT USER =================
    public UserResponse getCurrentUser(String email) {
        log.info("getCurrentUser for: {}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.error("User not found: {}", email);
                    return new UsernameNotFoundException("Utilisateur non trouvé");
                });

        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .prenom(user.getPrenom())
                .nom(user.getNom())
                .role(user.getRole().name())
                .actif(user.getActif())
                .build();
    }
}