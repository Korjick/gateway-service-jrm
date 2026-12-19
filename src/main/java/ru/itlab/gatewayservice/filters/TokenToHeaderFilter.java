package ru.itlab.gatewayservice.filters;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Передает имя аутентифицированного пользователя в микросервисы в заголовке X-User-Name.
 * Заголовок, пришедший от клиента, всегда удаляется, чтобы его нельзя было подделать.
 */
@Component
public class TokenToHeaderFilter implements GlobalFilter, Ordered {
    public static final String USERNAME_HEADER = "X-User-Name";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        return exchange.getPrincipal()
                .filter(Authentication.class::isInstance)
                .cast(Authentication.class)
                .map(authentication -> withUserNameHeader(exchange, authentication.getName()))
                .defaultIfEmpty(withoutUserNameHeader(exchange))
                .flatMap(chain::filter);
    }

    private ServerWebExchange withUserNameHeader(ServerWebExchange exchange, String username) {
        return exchange.mutate()
                .request(r -> r.headers(headers -> headers.set(USERNAME_HEADER, username)))
                .build();
    }

    private ServerWebExchange withoutUserNameHeader(ServerWebExchange exchange) {
        return exchange.mutate()
                .request(r -> r.headers(headers -> headers.remove(USERNAME_HEADER)))
                .build();
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }
}
