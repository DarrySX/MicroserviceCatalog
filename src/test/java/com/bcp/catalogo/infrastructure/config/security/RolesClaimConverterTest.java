package com.bcp.catalogo.infrastructure.config.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

@DisplayName("RolesClaimConverter")
class RolesClaimConverterTest {

    private final RolesClaimConverter converter = new RolesClaimConverter();

    private static Jwt jwtConClaims(Map<String, Object> claims) {
        return new Jwt("token", Instant.now(), Instant.now().plusSeconds(60),
                Map.of("alg", "HS256"), claims);
    }

    @Test
    @DisplayName("mapea el claim roles a authorities con prefijo ROLE_")
    void mapeaRolesConPrefijo() {
        Jwt jwt = jwtConClaims(Map.of("sub", "usuario", "roles", List.of("ADMIN", "USER")));

        assertThat(converter.convert(jwt))
                .extracting(GrantedAuthority::getAuthority)
                .containsExactlyInAnyOrder("ROLE_ADMIN", "ROLE_USER");
    }

    @Test
    @DisplayName("devuelve vacío cuando el token no trae roles")
    void sinRoles() {
        Jwt jwt = jwtConClaims(Map.of("sub", "usuario"));

        assertThat(converter.convert(jwt)).isEmpty();
    }
}
