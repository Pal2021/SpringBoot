package com.example.demo;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.security.Principal;

@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    @Autowired
    private RateLimiterService rateLimiterService;

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        if (handler instanceof HandlerMethod) {
            HandlerMethod handlerMethod = (HandlerMethod) handler;

            // Check for method-level annotation
            RateLimited rateLimited = handlerMethod.getMethodAnnotation(RateLimited.class);
            if (rateLimited != null) {
                String endpoint = rateLimited.endpoint();
                String identifier = getIdentifier(request, rateLimited.identifier());

                if (!rateLimiterService.isAllowed(endpoint, identifier)) {
                    response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                    response.getWriter().write("Rate limit exceeded. Please try again later.");
                    return false;
                }
            }
        }
        return true;
    }

    private String getIdentifier(HttpServletRequest request, String identifierType) {
        return switch (identifierType) {
            case "ip" -> getClientIpAddress(request);
            case "user" -> getUserId(request);
            case "session" -> request.getSession().getId();
            default -> "default";
        };
    }

    private String getClientIpAddress(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader != null) {
            return xfHeader.split(",")[0];
        }
        return request.getRemoteAddr();
    }

    private String getUserId(HttpServletRequest request) {
        // In real application, get from security context
        Principal principal = request.getUserPrincipal();
        return principal != null ? principal.getName() : "anonymous";
    }
}