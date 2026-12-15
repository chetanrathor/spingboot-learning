
package com.example.demo.config;

import com.example.demo.security.CustomUserDetailsService;
import com.example.demo.security.JwtService;

import io.jsonwebtoken.JwtException;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
@Order(Ordered.HIGHEST_PRECEDENCE + 99)
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    public WebSocketConfig(
            JwtService jwtService,
            CustomUserDetailsService userDetailsService
    ) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    // -----------------------------------------
    // MESSAGE BROKER CONFIGURATION
    // -----------------------------------------

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {

        // Backend -> Frontend destinations
        config.enableSimpleBroker("/topic", "/queue");

        // Frontend -> Backend destinations
        config.setApplicationDestinationPrefixes("/app");

        // User-specific destinations
        config.setUserDestinationPrefix("/user");
    }

    // -----------------------------------------
    // WEBSOCKET ENDPOINT
    // -----------------------------------------

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {

        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns(
                        "http://localhost:3000",
                        "http://localhost:5173"
                )
                .withSockJS();
    }

    // -----------------------------------------
    // JWT AUTHENTICATION INTERCEPTOR
    // -----------------------------------------

    @Override
    public void configureClientInboundChannel(
            ChannelRegistration registration
    ) {
        registration.interceptors(jwtAuthenticationInterceptor());
    }

    private ChannelInterceptor jwtAuthenticationInterceptor() {

        return new ChannelInterceptor() {

            @Override
            public Message<?> preSend(
                    Message<?> message,
                    MessageChannel channel
            ) {

                StompHeaderAccessor accessor =
                        StompHeaderAccessor.wrap(message);

                StompCommand command = accessor.getCommand();

                // Authenticate when the STOMP connection is established
                if (StompCommand.CONNECT.equals(command)) {

                    String authorization =
                            accessor.getFirstNativeHeader("Authorization");

                    if (authorization == null ||
                            !authorization.startsWith("Bearer ")) {

                        throw new AccessDeniedException(
                                "Missing or invalid Authorization header"
                        );
                    }

                    String token = authorization.substring(7);

                    try {

                        // Extract email from JWT
                        String email = jwtService.extractEmail(token);

                        // Load user from database
                        UserDetails userDetails =
                                userDetailsService.loadUserByUsername(email);

                        // Validate token
                        if (!jwtService.isTokenValid(token, userDetails)) {

                            throw new AccessDeniedException(
                                    "Invalid or expired JWT token"
                            );
                        }

                        // Create authenticated principal
                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken(
                                        userDetails,
                                        null,
                                        userDetails.getAuthorities()
                                );

                        // Associate authenticated user with WebSocket session
                        accessor.setUser(authentication);

                    } catch (
                            JwtException |
                            IllegalArgumentException |
                            UsernameNotFoundException exception
                    ) {

                        throw new AccessDeniedException(
                                "JWT authentication failed"
                        );
                    }
                }

                // Require authentication for client messages
                if (StompCommand.SEND.equals(command) ||
                        StompCommand.SUBSCRIBE.equals(command)) {

                    if (accessor.getUser() == null) {
                        throw new AccessDeniedException(
                                "WebSocket authentication required"
                        );
                    }

                    String destination = accessor.getDestination();

                    if (destination == null) {
                        throw new AccessDeniedException(
                                "Destination is required"
                        );
                    }

                    // Clients cannot publish directly to broker destinations
                    if (StompCommand.SEND.equals(command) &&
                            (destination.startsWith("/topic/") ||
                             destination.startsWith("/queue/") ||
                             destination.startsWith("/user/"))) {

                        throw new AccessDeniedException(
                                "Publishing to broker destinations is not allowed"
                        );
                    }

                    // Only allow the Todo subscriptions
                    if (StompCommand.SUBSCRIBE.equals(command) &&
                            !destination.equals("/topic/todos") &&
                            !destination.equals("/user/queue/todos")) {

                        throw new AccessDeniedException(
                                "Subscription to this destination is not allowed"
                        );
                    }
                }

                return message;
            }
        };
    }
}
