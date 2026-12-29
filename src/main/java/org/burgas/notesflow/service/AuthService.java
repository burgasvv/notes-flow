package org.burgas.notesflow.service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.burgas.notesflow.dao.identity.IdentityDetails;
import org.burgas.notesflow.dto.auth.AuthRequest;
import org.burgas.notesflow.dto.auth.AuthResponse;
import org.burgas.notesflow.security.JwtConfig;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtConfig jwtConfig;
    private final IdentityDetailsService identityDetailsService;

    public AuthResponse login(AuthRequest request, HttpServletRequest servletRequest) {
        if (isAlreadyAuthenticated(servletRequest)) {
            throw new IllegalStateException("You are already logged in");
        }

        if (request.email() == null || request.password() == null) {
            throw new IllegalArgumentException("Email and password must not be null");
        }

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        IdentityDetails identityDetails = (IdentityDetails) authentication.getPrincipal();
        assert identityDetails != null;
        String jwtToken = jwtConfig.generateToken(identityDetails);

        HttpSession session = servletRequest.getSession(true);
        session.setAttribute(JwtConfig.SESSION_TOKEN_KEY, jwtToken);

        return new AuthResponse(identityDetails.getId(), identityDetails.getUsername(), jwtToken);
    }

    private boolean isAlreadyAuthenticated(HttpServletRequest servletRequest) {
        Authentication currentAuth = SecurityContextHolder.getContext().getAuthentication();
        if (currentAuth != null
            && currentAuth.isAuthenticated()
            && currentAuth.getPrincipal() instanceof IdentityDetails) {
            return true;
        }
        HttpSession session = servletRequest.getSession(false);
        if (session != null) {
            Object tokenObj = session.getAttribute(JwtConfig.SESSION_TOKEN_KEY);
            if (tokenObj instanceof String token && !token.isBlank()) {
                try {
                    String email = jwtConfig.extractUsername(token);
                    UserDetails userDetails = identityDetailsService.loadUserByUsername(email);
                    if (jwtConfig.isTokenValid(token, userDetails)) {
                        return true;
                    }
                } catch (Exception ignored) {
                }
                session.invalidate();
            }
        }

        return false;
    }

    public void logout(HttpServletRequest servletRequest) {
        HttpSession session = servletRequest.getSession(false);
        if (session != null) {
            Object tokenObj = session.getAttribute(JwtConfig.SESSION_TOKEN_KEY);
            if (tokenObj instanceof String token) {
                jwtConfig.blacklistToken(token);
            }
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
    }
}
