package ru.itlab.gatewayservice.filters;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static ru.itlab.gatewayservice.filters.TokenToHeaderFilter.USERNAME_HEADER;

class TokenToHeaderFilterTest {

    private final TokenToHeaderFilter filter = new TokenToHeaderFilter();

    @Test
    void filter_setsUserNameHeader_fromAuthenticatedPrincipal() {
        var request = MockServerHttpRequest.get("/v1/menu-orders").header(USERNAME_HEADER, "spoofed").build();
        ServerWebExchange exchange = MockServerWebExchange.builder(request)
                .principal(new TestingAuthenticationToken("alice", null))
                .build();

        assertThat(forwardedHeader(exchange)).isEqualTo("alice");
    }

    @Test
    void filter_removesClientHeader_forAnonymousRequest() {
        var request = MockServerHttpRequest.get("/v1/menu-items").header(USERNAME_HEADER, "spoofed").build();
        ServerWebExchange exchange = MockServerWebExchange.from(request);

        assertThat(forwardedHeader(exchange)).isNull();
    }

    private String forwardedHeader(ServerWebExchange exchange) {
        var captured = new AtomicReference<ServerWebExchange>();
        GatewayFilterChain chain = ex -> {
            captured.set(ex);
            return Mono.empty();
        };
        filter.filter(exchange, chain).block();
        return captured.get().getRequest().getHeaders().getFirst(USERNAME_HEADER);
    }
}
