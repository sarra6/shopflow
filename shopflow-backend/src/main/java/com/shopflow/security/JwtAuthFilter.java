package com.shopflow.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");
        final String token;

        log.info("JWT Filter - Processing: {} AuthHeader: {}", request.getRequestURI(), authHeader != null ? "present" : "null");

        // 1. Vérification de la présence du header Authorization
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.info("JWT Filter - No Bearer token");
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // 2. Extraction du token
            token = authHeader.substring(7);

            // 3. Extraction de l'email
            String email = jwtService.extractEmail(token);
            log.info("JWT Filter - Email from token: {}", email);

            if (email == null) {
                log.error("JWT Filter - Email is NULL from token");
                filterChain.doFilter(request, response);
                return;
            }

            // 4. Si l'utilisateur n'est pas encore authentifié
            if (SecurityContextHolder.getContext().getAuthentication() == null) {

                // 5. Chargement de l'utilisateur
                UserDetails userDetails = userDetailsService.loadUserByUsername(email);
                log.info("JWT Filter - User loaded: {}", userDetails.getUsername());

                // 6. Validation du token
                boolean isValid = jwtService.isTokenValid(token, email);
                log.info("JWT Filter - Token valid: {}", isValid);

                if (isValid) {
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );

                    authToken.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request)
                    );

                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    log.info("JWT Filter - Auth SUCCESS for: {}", email);
                } else {
                    log.error("JWT Filter - Token INVALID");
                }
            }
        } catch (Exception e) {
            log.error("JWT Filter - ERROR: {}", e.getMessage(), e);
        }

        filterChain.doFilter(request, response);
    }
}