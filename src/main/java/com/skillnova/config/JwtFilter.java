package com.skillnova.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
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
public class JwtFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        // Step 1 - read Authorization header
        // header looks like: "Bearer eyJhbGci..."
        String authHeader = request.getHeader("Authorization");

        // Step 2 - check if header exists and starts with Bearer
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            // no token - just continue
            // SecurityConfig will decide if this URL needs token
            filterChain.doFilter(request, response);
            return;
        }

        // Step 3 - extract token from header
        // remove "Bearer " (7 characters) from start
        String token = authHeader.substring(7);

        // Step 4 - extract email from token
        String email = jwtUtil.extractEmail(token);

        // Step 5 - if email found and user not already authenticated
        if (email != null && 
            SecurityContextHolder.getContext().getAuthentication() == null) {

            // Step 6 - load user details from DB
            UserDetails userDetails = userDetailsService.loadUserByUsername(email);

            // Step 7 - validate token
            if (jwtUtil.validateToken(token)) {

                // Step 8 - create authentication object
                UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                    );

                authToken.setDetails(
                    new WebAuthenticationDetailsSource()
                        .buildDetails(request)
                );

                // Step 9 - tell Spring Security this user is authenticated
                SecurityContextHolder.getContext()
                    .setAuthentication(authToken);
            }
        }

        // Step 10 - continue to next filter or controller
        filterChain.doFilter(request, response);
    }
}