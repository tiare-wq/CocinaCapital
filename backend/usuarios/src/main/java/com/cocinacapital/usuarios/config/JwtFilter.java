package com.cocinacapital.usuarios.config;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

import com.cocinacapital.usuarios.service.JwtService;
import com.cocinacapital.usuarios.service.MyUserDetailsService;

@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final MyUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null
                && authHeader.startsWith("Bearer ")
                && SecurityContextHolder.getContext().getAuthentication() == null) {

            String token = authHeader.substring(7).trim();

            if (!token.isEmpty()) {
                try {
                    // El subject del JWT contiene exclusivamente el ID del usuario.
                    Long usuarioId = Long.valueOf(jwtService.extractId(token));
                    UserDetails userDetails = userDetailsService.loadUserById(usuarioId);

                    if (jwtService.validateToken(token, userDetails)) {
                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken(
                                        userDetails,
                                        null,
                                        userDetails.getAuthorities());

                        authentication.setDetails(
                                new WebAuthenticationDetailsSource().buildDetails(request));

                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    }
                } catch (JwtException | IllegalArgumentException | UsernameNotFoundException ex) {
                    // Token inválido, vencido o asociado a un usuario inexistente.
                    // Se continúa sin autenticar; Spring Security responderá 401
                    // si el endpoint requiere autenticación.
                    SecurityContextHolder.clearContext();
                }
            }
        }

        // Debe ejecutarse siempre, haya token, no haya token o sea inválido.
        filterChain.doFilter(request, response);
    }
}