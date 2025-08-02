package com.example.auth_service.security;

import com.example.auth_service.jwt.JwtUtil;
import com.example.auth_service.service.GrpcUserClient;
import com.example.common.user.UserProto;
import jakarta.servlet.http.Cookie;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private final JwtUtil jwtUtil;
    private final GrpcUserClient grpcUserClient;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();

        String email = oAuth2User.getAttribute("email");
        String role = createUser(authentication, oAuth2User);
        generateJwt(response, email, role);
        setRedirect(request, response);
    }

    private void setRedirect(HttpServletRequest request, HttpServletResponse response) {
        String redirectUri = "http://localhost:8080";
        if (request.getCookies() != null) {
            for (Cookie cookieItem : request.getCookies()) {
                if ("redirect_uri".equals(cookieItem.getName())) {
                    redirectUri = cookieItem.getValue();
                    break;
                }
            }
        }

        response.setStatus(HttpStatus.SEE_OTHER.value());
        response.setHeader("Location", redirectUri);
    }

    private void generateJwt(HttpServletResponse response, String email, String role) {
        String token = jwtUtil.generateToken(email, role);
        Cookie cookie = new Cookie("jwt", token);
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath("/");
        cookie.setMaxAge(3600);
        response.addCookie(cookie);
    }

    private String createUser(Authentication authentication, OAuth2User oAuth2User) {
        String email = oAuth2User.getAttribute("email");
        String fName = oAuth2User.getAttribute("given_name");
        String lName = oAuth2User.getAttribute("family_name");
        String providerId = oAuth2User.getName();
        String provider = null;
        if (authentication instanceof OAuth2AuthenticationToken oauthToken) {
            provider = oauthToken.getAuthorizedClientRegistrationId();
        }

        log.info("OAuth2 success login for user: {}", email);
        UserProto.UserCreatedEvent event = UserProto.UserCreatedEvent.newBuilder()
                .setEmail(email)
                .setFirstName(fName)
                .setLastName(lName)
                .setProvider(provider)
                .setProviderId(providerId)
                .build();

        return grpcUserClient.createUser(event);
    }
}

