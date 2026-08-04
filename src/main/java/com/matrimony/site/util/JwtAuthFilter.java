package com.matrimony.site.util;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        System.out.println("------------------------");
        System.out.println(request.getRequestURI());
        String authHeader = request.getHeader("Authorization");
        System.out.println("Authorization Header = " + authHeader);
        String token = null;
        String email = null;

        // 1. Check header exists and starts with "Bearer "
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7); // strip "Bearer " prefix
            try {
                email = jwtUtil.extractEmail(token);
            } catch (Exception e) {
                // token invalid/expired/malformed — leave email as null, request stays unauthenticated
            }
        }

        // 2. If we got an email AND user isn't already authenticated in this request
        if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            System.out.println("Email from Token = " + email);

            UserDetails userDetails = userDetailsService.loadUserByUsername(email);

            System.out.println("User Found = " + userDetails.getUsername());
            // 3. Validate token matches this user and isn't expired
            if (jwtUtil.isTokenValid(token, userDetails)) {
                System.out.println("Token Valid");
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails, null, userDetails.getAuthorities());

                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // 4. Tell Spring Security: this request is authenticated
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // 5. Always continue the filter chain — whether authenticated or not
        filterChain.doFilter(request, response);
    }
}