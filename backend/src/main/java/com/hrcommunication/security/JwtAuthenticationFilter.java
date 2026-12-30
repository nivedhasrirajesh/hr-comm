package com.hrcommunication.security;

import com.hrcommunication.entity.User;
import com.hrcommunication.repository.UserRepository;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Reads the Bearer token of each request. The user is loaded from the database every time,
 * so a deactivated account or a changed role takes effect at once.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String PREFIX = "Bearer ";

    private final JwtService jwtService;
    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith(PREFIX)) {
            authenticate(header.substring(PREFIX.length()));
        }
        chain.doFilter(request, response);
    }

    private void authenticate(String token) {
        try {
            JwtService.TokenData data = jwtService.parse(token);
            userRepository.findWithRoleById(data.userId())
                    .filter(User::isActive)
                    .filter(user -> data.version() != null && user.getTokenVersion() == data.version())
                    .ifPresent(this::setAuthentication);
        } catch (JwtException | IllegalArgumentException e) {
            // Not a valid token: the request continues without a user and gets a 401.
            logger.debug("Rejected an invalid token");
        }
    }

    private void setAuthentication(User user) {
        CurrentUser principal = new CurrentUser(user.getId(), user.getEmployeeCode(), user.getRole().getName());
        var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + principal.role().name()));
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new UsernamePasswordAuthenticationToken(principal, null, authorities));
        SecurityContextHolder.setContext(context);
    }
}
