package ru.itlab.gatewayservice.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class KeycloakClientAuthoritiesConverterTest {

    private final KeycloakClientAuthoritiesConverter converter = new KeycloakClientAuthoritiesConverter();

    @Test
    void convert_mapsRolesClaimToRoleAuthorities() {
        Jwt jwt = jwtBuilder().claim("roles", List.of("USER", "ADMIN")).build();

        List<String> authorities = converter.convert(jwt).map(GrantedAuthority::getAuthority).collectList().block();

        assertThat(authorities).containsExactly("ROLE_USER", "ROLE_ADMIN");
    }

    @Test
    void convert_returnsEmpty_whenNoRolesClaim() {
        Jwt jwt = jwtBuilder().claim("preferred_username", "user").build();

        assertThat(converter.convert(jwt).collectList().block()).isEmpty();
    }

    private static Jwt.Builder jwtBuilder() {
        return Jwt.withTokenValue("token").header("alg", "none");
    }
}
