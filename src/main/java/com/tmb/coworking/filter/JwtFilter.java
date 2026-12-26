package com.tmb.coworking.filter;

import com.tmb.coworking.configuration.JwtUtils;
import com.tmb.coworking.user.CustomUserDetailService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {
    private final CustomUserDetailService accounts;
    private final JwtUtils tokens;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            try {
                var account = accounts.loadById(tokens.extractUserId(header.substring(7)));
                account.eraseCredentials();
                var auth = UsernamePasswordAuthenticationToken.authenticated(account, null, account.getAuthorities());
                SecurityContextHolder.getContext().setAuthentication(auth);
            } catch (JwtException | IllegalArgumentException | UsernameNotFoundException ignored) {
                // Les routes publiques restent accessibles. Spring Security protège les autres.
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request, response);
    }
}
