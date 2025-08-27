package com.meetup.api_gateway.filter;

import com.meetup.api_gateway.exceptions.AuthorisationDeniedException;
import com.meetup.api_gateway.utils.JwtUtil;
import org.apache.http.HttpHeaders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.stereotype.Component;

@Component
public class JwtFilter extends AbstractGatewayFilterFactory<JwtFilter.Config> {
    @Autowired
    private RouteFilter routeFilter;
    @Autowired
    private JwtUtil jwtUtil;
    public JwtFilter(){
        super(Config.class);
    }
    public static class Config{}

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            // no validation for public urls
            if (!routeFilter.isSecured.test(exchange.getRequest())) return chain.filter(exchange);
            // Check if Authorization header exists
            String authHeader = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                throw new AuthorisationDeniedException("Authorization header not found or invalid.");
            }

            // Extract and validate token
            String token = authHeader.substring(7);
            jwtUtil.validateAccessToken(token);

            // Mutate request with X-Auth-User header and rebuild exchange
            var mutatedRequest = exchange.getRequest().mutate()
                    .header("X-Auth-User", jwtUtil.getSubject(token))
                    .build();

            var mutatedExchange = exchange.mutate()
                    .request(mutatedRequest)
                    .build();

            return chain.filter(mutatedExchange);
        };
    }



}
