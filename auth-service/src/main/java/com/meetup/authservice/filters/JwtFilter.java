package com.meetup.authservice.filters;

import com.meetup.authservice.services.authentication.AccessTokenService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {
    private final UserDetailsService userDetailsService;
    private final AccessTokenService accessTokenService;
    private static final List<String> PUBLIC_API = List.of("/auth/signin","/auth/signup","/auth/verify");
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String path = request.getServletPath();

        if(PUBLIC_API.contains(path)){
            filterChain.doFilter(request,response);
            return;
        }

        String email, access_token = null;

        // authorization header
        final String authorisationHeader = request.getHeader("Authorization");
        if(authorisationHeader != null && authorisationHeader.startsWith("Bearer ")){
            access_token = authorisationHeader.substring(7);
        }else{
            Cookie[] cookies = request.getCookies();
            if(cookies != null){
                for(Cookie cookie : cookies){
                    if("access_token".equals(cookie.getName())){
                        access_token = cookie.getValue();
                        break;
                    }
                }
            }
        }

        // validation
        if(access_token != null){
            email = accessTokenService.getSubject(access_token);
            if(email != null && SecurityContextHolder.getContext().getAuthentication() == null){
                UserDetails userDetails = userDetailsService.loadUserByUsername(email);
                accessTokenService.validateAccessToken(access_token);
                UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(userDetails,null,userDetails.getAuthorities());
                authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authenticationToken);
            }
        }


        filterChain.doFilter(request,response);
    }
}
