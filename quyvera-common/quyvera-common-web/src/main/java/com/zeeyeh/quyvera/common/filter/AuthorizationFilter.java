package com.zeeyeh.quyvera.common.filter;

import com.zeeyeh.quyvera.common.entity.CurrentUserPrincipal;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * @author Qinloren
 * @date 2026/10/20 18:13
 */
public class AuthorizationFilter extends OncePerRequestFilter {

    @Override
    public void doFilterInternal(HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain filterChain) throws ServletException, IOException {
        String userId = request.getHeader("X-User-Id");
        String sessionId = request.getHeader("X-Session-Id");
        String accessId = request.getHeader("X-Access-Id");
        if (StringUtils.isNotBlank(userId) && StringUtils.isNotBlank(sessionId) && StringUtils.isNotBlank(accessId)) {
            try {
                CurrentUserPrincipal principal = new CurrentUserPrincipal(Long.parseLong(userId), sessionId, accessId);
                UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(principal, null, List.of());
                SecurityContext context = SecurityContextHolder.createEmptyContext();
                context.setAuthentication(usernamePasswordAuthenticationToken);
                SecurityContextHolder.setContext(context);
            } catch (NumberFormatException ignored) {
            }
        }
        filterChain.doFilter(request, response);
    }
}
