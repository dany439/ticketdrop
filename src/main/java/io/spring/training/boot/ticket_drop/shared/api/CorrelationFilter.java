package io.spring.training.boot.ticket_drop.shared.api;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.util.UUID;

@Component
public class CorrelationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(CorrelationFilter.class);
    private static final String CORRELATION_HEADER = "X-Correlation-Id";
    private static final String TIME_HEADER = "Response-Time";
    static final String MDC_KEY = "correlationId";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        var start = System.nanoTime();
        String correlationId = request.getHeader(CORRELATION_HEADER);

        if(correlationId != null) {
            try {
                correlationId = correlationId.strip();
                UUID parsed = UUID.fromString(correlationId);
                if (!parsed.toString().equalsIgnoreCase(correlationId)) {
                    correlationId = null;
                }
            } catch (IllegalArgumentException e) {
                correlationId = null;
            }
        }
        if (correlationId == null) {
                correlationId = UUID.randomUUID().toString();
            }

        response.setHeader(CORRELATION_HEADER, correlationId);

        var responseWrapper = new ContentCachingResponseWrapper(response);
        try {
            MDC.put(MDC_KEY, correlationId);
            // 2. Pass the request down the filter chain (mandatory to reach the controller)
            filterChain.doFilter(request, responseWrapper);
        } finally {
            var total = (System.nanoTime() - start) / 1000_000; // result is time in milliseconds
            response.setHeader(TIME_HEADER, total + " ms");
            log.info("{} answered {} to ID: {}, response time: {} ms",
                    request.getRequestURI(), response.getStatus(), correlationId, total);
            MDC.remove(MDC_KEY);
            responseWrapper.copyBodyToResponse();
        }
    }
}

