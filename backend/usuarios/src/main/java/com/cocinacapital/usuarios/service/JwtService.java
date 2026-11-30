package com.cocinacapital.usuarios.service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.cocinacapital.usuarios.entity.Usuario;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    @Value("${JWT_SECRET}")
    private String secretKey;

    public String generarToken(Long id) {
        Map<String, Object> claims = new HashMap<>();
        long ahora = System.currentTimeMillis();
        long expiracion = ahora + (1000L * 60 * 60 * 24 * 60); // 60 días

        return Jwts.builder()
                .claims(claims)
                .subject(String.valueOf(id))
                .issuedAt(new Date(ahora))
                .expiration(new Date(expiracion))
                .signWith(getKey())
                .compact();
    }

    private SecretKey getKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String extractId(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimResolver) {
        Claims claims = extractAllClaims(token);
        return claimResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean validateToken(String token, UserDetails userDetails) {
        // extractId también verifica firma y vencimiento al analizar el JWT.
        if (!(userDetails instanceof Usuario usuario)) {
            return false;
        }

        return String.valueOf(usuario.getUsuarioID()).equals(extractId(token));
    }
}
