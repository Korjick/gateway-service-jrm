package ru.itlab.gatewayservice.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Optional;

/**
 * Извлекает роли из claim "roles" JWT (маппер клиента в Keycloak) и превращает их в ROLE_*.
 */
@Component
public class KeycloakClientAuthoritiesConverter implements Converter<Jwt, Flux<GrantedAuthority>> {

    private static final String ROLES_CLAIM = "roles";

    @Override
    public Flux<GrantedAuthority> convert(Jwt source) {
        List<String> roles = Optional.ofNullable(source.getClaimAsStringList(ROLES_CLAIM)).orElse(List.of());
        return Flux.fromIterable(roles)
                .map("ROLE_%s"::formatted)
                .map(SimpleGrantedAuthority::new);
    }
}
