package com.example.api_gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpCookie;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.server.WebFilter;

import java.util.List;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http, RedirectEntryPoint redirectEntryPoint) {
        http
                .authorizeExchange(exchanges -> exchanges
                        .pathMatchers("/auth/**").permitAll()
                        .anyExchange().authenticated()
                )
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(Customizer.withDefaults())
                        .authenticationEntryPoint(redirectEntryPoint)
                );

        return http.build();
    }

    public WebFilter jwtFromCookieAuthenticationFilter() {
        return (exchange, chain) -> {
            List<HttpCookie> cookies = exchange.getRequest().getCookies().get("jwt");
            if (cookies != null && !cookies.isEmpty()) {
                String token = cookies.get(0).getValue();
                exchange.getRequest().mutate()
                        .headers(headers -> headers.setBearerAuth(token));
            }
            return chain.filter(exchange);
        };
    }
}

