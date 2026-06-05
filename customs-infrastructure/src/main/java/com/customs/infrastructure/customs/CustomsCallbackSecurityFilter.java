package com.customs.infrastructure.customs;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class CustomsCallbackSecurityFilter extends OncePerRequestFilter {

    private final Set<String> allowedIps;
    private final boolean ipWhitelistEnabled;

    public CustomsCallbackSecurityFilter(
            @Value("${customs.callback.ip-whitelist:}") String ipWhitelist,
            @Value("${customs.callback.ip-whitelist-enabled:true}") boolean ipWhitelistEnabled) {
        this.ipWhitelistEnabled = ipWhitelistEnabled;
        this.allowedIps = (ipWhitelist == null || ipWhitelist.isBlank())
                ? Set.of()
                : Arrays.stream(ipWhitelist.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toSet());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                     HttpServletResponse response,
                                     FilterChain chain) throws ServletException, IOException {
        if (!ipWhitelistEnabled || allowedIps.isEmpty()) {
            chain.doFilter(request, response);
            return;
        }

        String clientIp = getClientIp(request);
        if (!allowedIps.contains(clientIp)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setContentType("application/xml;charset=UTF-8");
            response.getWriter().write(
                    "<Response><Code>10403</Code><Message>IP not allowed: " + clientIp + "</Message></Response>");
            return;
        }

        chain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/v1/customs/callback");
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isBlank()) {
            return xForwardedFor.split(",")[0].trim();
        }
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isBlank()) {
            return xRealIp;
        }
        return request.getRemoteAddr();
    }
}
