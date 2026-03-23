package com.taskscheduler.taskservice.config;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class RequestIdFilter implements Filter {

    public static final String REQUEST_ID_HEADER = "X-Request-Id";
    public static final String REQUEST_ID = "requestId";

    // The API Gateway is responsible for generating X-Request-Id.
    // This service rejects requests that do not include X-Request-Id.

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        String id = httpRequest.getHeader(REQUEST_ID_HEADER);

        // Reject requests that do not have X-Request-Id — gateway must set it.
        if (id == null || id.isBlank()) {
            httpResponse.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            httpResponse.setContentType("application/json");
            httpResponse.getWriter().write("{\"error\":\"Missing X-Request-Id header\"}");
            return;
        }

        MDC.put(REQUEST_ID, id);
        try {
            // Echo the request id so clients and gateway can correlate
            httpResponse.setHeader(REQUEST_ID_HEADER, id);
            chain.doFilter(request, response);
        } finally {
            MDC.remove(REQUEST_ID);
        }
    }
}
