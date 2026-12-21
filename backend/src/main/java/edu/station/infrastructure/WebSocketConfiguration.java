package edu.station.infrastructure;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.http.HttpStatus;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Configuration
@EnableWebSocket
public class WebSocketConfiguration implements WebSocketConfigurer {
    private final MeasurementWebSocketHandler handler;
    private final HandshakeInterceptor authentication;

    public WebSocketConfiguration(MeasurementWebSocketHandler handler, UserDetailsService users, PasswordEncoder encoder) {
        this.handler = handler;
        this.authentication = new BasicTokenHandshakeInterceptor(users, encoder);
    }

    @Override public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(handler, "/ws/measurements").addInterceptors(authentication);
    }

    private record BasicTokenHandshakeInterceptor(UserDetailsService users, PasswordEncoder encoder) implements HandshakeInterceptor {
        @Override public boolean beforeHandshake(org.springframework.http.server.ServerHttpRequest request,
                org.springframework.http.server.ServerHttpResponse response,
                org.springframework.web.socket.WebSocketHandler wsHandler,
                java.util.Map<String, Object> attributes) {
            try {
                String token = org.springframework.web.util.UriComponentsBuilder.fromUri(request.getURI()).build()
                        .getQueryParams().getFirst("token");
                if (token == null) throw new IllegalArgumentException();
                token = org.springframework.web.util.UriUtils.decode(token, StandardCharsets.UTF_8);
                String credentials = new String(Base64.getDecoder().decode(token), StandardCharsets.UTF_8);
                int separator = credentials.indexOf(':');
                if (separator < 1) throw new IllegalArgumentException();
                String username = credentials.substring(0, separator);
                var user = users.loadUserByUsername(username);
                if (!user.isEnabled() || !user.isAccountNonLocked() || !user.isAccountNonExpired()
                        || !user.isCredentialsNonExpired() || !encoder.matches(credentials.substring(separator + 1), user.getPassword()))
                    throw new IllegalArgumentException();
                attributes.put("authenticatedUser", username);
                return true;
            } catch (RuntimeException failure) {
                response.setStatusCode(HttpStatus.UNAUTHORIZED);
                return false;
            }
        }
        @Override public void afterHandshake(org.springframework.http.server.ServerHttpRequest request,
                org.springframework.http.server.ServerHttpResponse response,
                org.springframework.web.socket.WebSocketHandler wsHandler, Exception exception) { }
    }
}
