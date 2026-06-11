package com.codebattle.security;

import com.codebattle.entity.Match;
import com.codebattle.repository.MatchRepository;
import io.jsonwebtoken.JwtException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private MatchRepository matchRepository;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor != null) {
            if (StompCommand.CONNECT.equals(accessor.getCommand())) {
                List<String> authorization = accessor.getNativeHeader("Authorization");
                if (authorization != null && !authorization.isEmpty()) {
                    String token = authorization.get(0).split(" ")[1];
                    try {
                        String username = jwtUtil.extractUsername(token);
                        UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                        if (jwtUtil.validateToken(token, userDetails)) {
                            UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                                    userDetails, null, userDetails.getAuthorities());
                            accessor.setUser(authentication);
                        } else {
                            throw new AccessDeniedException("Invalid JWT token");
                        }
                    } catch (JwtException | IllegalArgumentException e) {
                        throw new AccessDeniedException("Invalid JWT token: " + e.getMessage());
                    }
                } else {
                    throw new AccessDeniedException("Missing JWT token");
                }
            } else if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
                String destination = accessor.getDestination();
                if (destination != null) {
                    if (accessor.getUser() == null || accessor.getUser().getName() == null) {
                        throw new AccessDeniedException("User not authenticated for subscription");
                    }
                    String currentUsername = accessor.getUser().getName();

                    if (destination.startsWith("/topic/match-status/")) {
                        String targetUsername = destination.substring("/topic/match-status/".length());
                        if (!currentUsername.equals(targetUsername)) {
                            throw new AccessDeniedException("Unauthorized to subscribe to this match status");
                        }
                    } else if (destination.startsWith("/topic/match/")) {
                        // Extract just the UUID portion — destination may be /topic/match/{id} or /topic/match/{id}/progress
                        String afterPrefix = destination.substring("/topic/match/".length());
                        // Take only the first segment (the UUID), ignore anything after '/'
                        String matchIdStr = afterPrefix.contains("/") 
                            ? afterPrefix.substring(0, afterPrefix.indexOf("/")) 
                            : afterPrefix;
                        try {
                            UUID battleId = UUID.fromString(matchIdStr);
                            Optional<Match> matchOpt = matchRepository.findByBattleId(battleId);
                            if (matchOpt.isPresent()) {
                                Match match = matchOpt.get();
                                boolean isPlayer1 = match.getPlayer1() != null && currentUsername.equals(match.getPlayer1().getUsername());
                                boolean isPlayer2 = match.getPlayer2() != null && currentUsername.equals(match.getPlayer2().getUsername());
                                
                                if (!isPlayer1 && !isPlayer2) {
                                    throw new AccessDeniedException("Unauthorized to subscribe to this match");
                                }
                            } else {
                                throw new AccessDeniedException("Match not found");
                            }
                        } catch (IllegalArgumentException e) {
                            throw new AccessDeniedException("Invalid match ID format: " + matchIdStr);
                        }
                    } else if (destination.startsWith("/topic/user/")) {
                        // User-specific topics — just verify the username matches
                        String afterPrefix = destination.substring("/topic/user/".length());
                        String targetUsername = afterPrefix.contains("/")
                            ? afterPrefix.substring(0, afterPrefix.indexOf("/"))
                            : afterPrefix;
                        if (!currentUsername.equals(targetUsername)) {
                            throw new AccessDeniedException("Unauthorized to subscribe to this user topic");
                        }
                    }
                }
            }
        }
        return message;
    }
}
