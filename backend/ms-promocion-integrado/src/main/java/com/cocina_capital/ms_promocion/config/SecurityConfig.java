package com.cocina_capital.ms_promocion.config;

import java.util.Base64;
import javax.crypto.spec.SecretKeySpec;
import jakarta.servlet.DispatcherType;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public JwtDecoder jwtDecoder(
            @Value("${JWT_SECRET}") String secret,
            @Value("${JWT_ISSUER}") String issuer) {

        byte[] key = Base64.getDecoder().decode(secret);

        if (key.length < 32) {
            throw new IllegalStateException(
                "JWT_SECRET debe contener al menos 32 bytes decodificados"
            );
        }

        var secretKey = new SecretKeySpec(
            key, "HmacSHA256"
        );

        var decoder = NimbusJwtDecoder
                .withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        decoder.setJwtValidator(
            JwtValidators.createDefaultWithIssuer(issuer)
        );

        return decoder;
    }

    @Bean
    public SecurityFilterChain security(HttpSecurity http)
            throws Exception {

        var roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("roles");
        roles.setAuthorityPrefix("ROLE_");

        var converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(roles);

        return http
                .csrf(c -> c.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                ))
                .authorizeHttpRequests(a -> a

                    .dispatcherTypeMatchers(
                        DispatcherType.ERROR
                    ).permitAll()

                    .requestMatchers(
                        HttpMethod.GET,
                        "/api/promociones/**"
                    ).permitAll()

                    .requestMatchers(
                        HttpMethod.POST,
                        "/api/tickets/canjear"
                    ).authenticated()

                    .requestMatchers(
                        HttpMethod.GET,
                        "/api/tickets/mis-tickets"
                    ).authenticated()

                    .requestMatchers(
                        HttpMethod.POST,
                        "/api/tickets/validar"
                    ).hasAnyRole("ADMIN", "PERSONAL")

                    .anyRequest().hasRole("ADMIN")
                )
                .oauth2ResourceServer(oauth -> oauth
                    .jwt(jwt -> jwt
                        .jwtAuthenticationConverter(converter)
                    )
                )
                .build();
    }
}