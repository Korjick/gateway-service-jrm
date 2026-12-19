package ru.itlab.gatewayservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.oidc.StandardClaimNames;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;
import reactor.core.publisher.Flux;

/**
 * Gateway Service как OAuth 2.0 Resource Server: проверяет JWT, выданный Keycloak,
 * и авторизует запросы по ролям. Остальные микросервисы о безопасности не знают.
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                .authorizeExchange(exchange -> exchange
                        .pathMatchers("/actuator/**").permitAll()
                        // Menu Service
                        .pathMatchers(HttpMethod.GET, "/v1/menu-items/**").permitAll()
                        .pathMatchers(HttpMethod.POST, "/v1/menu-items/menu-info").permitAll()
                        .pathMatchers(HttpMethod.POST, "/v1/menu-items/**").hasRole("ADMIN")
                        .pathMatchers(HttpMethod.DELETE, "/v1/menu-items/**").hasRole("ADMIN")
                        .pathMatchers(HttpMethod.PATCH, "/v1/menu-items/**").hasRole("ADMIN")
                        // Orders Service
                        .pathMatchers("/v1/menu-orders/**").hasRole("USER")
                        // Review Service
                        .pathMatchers(HttpMethod.POST, "/v1/reviews/ratings").permitAll()
                        .pathMatchers(HttpMethod.POST, "/v1/reviews/**").hasRole("USER")
                        .pathMatchers(HttpMethod.GET, "/v1/reviews/my/**").hasRole("USER")
                        .pathMatchers(HttpMethod.GET, "/v1/reviews/menu-item/**").permitAll()
                        .pathMatchers(HttpMethod.GET, "/v1/reviews/{id}").permitAll()
                        // Menu Aggregate Service
                        .pathMatchers(HttpMethod.GET, "/v1/menu-aggregate/**").permitAll()
                        .anyExchange().authenticated())
                // сервер ресурсов с JWT-токенами
                .oauth2ResourceServer(customizer -> customizer.jwt(Customizer.withDefaults()))
                // stateless: сессии не храним
                .securityContextRepository(NoOpServerSecurityContextRepository.getInstance())
                // CSRF не нужен: с браузером напрямую не работаем, токен передается в заголовке
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .build();
    }

    /**
     * Преобразует JWT в Authentication: роли берет из claim "roles", имя пользователя - из preferred_username.
     */
    @Bean
    public ReactiveJwtAuthenticationConverter authenticationConverter(
            Converter<Jwt, Flux<GrantedAuthority>> authoritiesConverter) {
        var authenticationConverter = new ReactiveJwtAuthenticationConverter();
        authenticationConverter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);
        authenticationConverter.setPrincipalClaimName(StandardClaimNames.PREFERRED_USERNAME);
        return authenticationConverter;
    }
}
