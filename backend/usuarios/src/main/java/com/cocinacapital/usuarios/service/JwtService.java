package com.cocinacapital.usuarios.service;

import java.util.Date;
import java.util.List;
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

    @Value("${JWT_ISSUER}")
    private String issuer;

    public String generarToken(Long id) {

        long ahora = System.currentTimeMillis();
        long expiracion = ahora + (1000L * 60 * 60 * 24 * 60);

        return Jwts.builder()
                .subject(String.valueOf(id))
                .issuer(issuer)
                .claim("roles", List.of("USER"))
                .issuedAt(new Date(ahora))
                .expiration(new Date(expiracion))
                .signWith(getKey(), Jwts.SIG.HS256)
                .compact();
    }

    private SecretKey getKey() {

        byte[] keyBytes = Decoders.BASE64.decode(secretKey);

        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String extractId(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    private <T> T extractClaim(
            String token,
            Function<Claims, T> claimResolver) {

        Claims claims = extractAllClaims(token);

        return claimResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(getKey())
                .requireIssuer(issuer)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean validateToken(
            String token,
            UserDetails userDetails) {

        if (!(userDetails instanceof Usuario usuario)) {
            return false;
        }

        return String.valueOf(usuario.getUsuarioID())
                .equals(extractId(token));
    }
}