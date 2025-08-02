package com.example.api_gateway.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.server.ServerAuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class RedirectEntryPoint implements ServerAuthenticationEntryPoint {
    @Override
    public Mono<Void> commence(ServerWebExchange exchange, AuthenticationException ex) {
        URI originalUri = exchange.getRequest().getURI();
        String redirectAfterLogin = URLEncoder.encode(originalUri.toString(), StandardCharsets.UTF_8);

        URI loginUri = URI.create("http://localhost:8081/oauth2/authorize/google");
        exchange.getResponse().setStatusCode(HttpStatus.SEE_OTHER);
        exchange.getResponse().getHeaders().setLocation(loginUri);

        ResponseCookie cookie = ResponseCookie.from("redirect_uri", redirectAfterLogin)
                .path("/")
                .httpOnly(true)
                .maxAge(300)
                .build();
        exchange.getResponse().addCookie(cookie);

        return exchange.getResponse().setComplete();
    }
}
