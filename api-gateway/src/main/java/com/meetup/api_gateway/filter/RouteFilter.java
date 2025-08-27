package com.meetup.api_gateway.filter;

import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Predicate;

@Component
public class RouteFilter {

    public static final List<String> PUBLIC_ENDPOINTS
            = List.of("/auth/signin","/auth/signup","/auth/refresh","/auth/verify","/eureka","/api-docs");
    public Predicate<ServerHttpRequest> isSecured
            = serverHttpRequest -> PUBLIC_ENDPOINTS
                                .stream()
                                .noneMatch(uri -> serverHttpRequest.getURI().getPath().contains(uri));
}
