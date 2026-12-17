package vn.greenlight.backend;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
final class KycRequestLogging extends OncePerRequestFilter {
    private static final Logger LOG = LoggerFactory.getLogger(KycRequestLogging.class);
    private static final String PATH = "/api/mobile/user/kyc/application";

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !"POST".equals(request.getMethod())
                || !(request.getContextPath() + PATH).equals(request.getRequestURI());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        UUID id = UUID.randomUUID();
        long started = System.nanoTime();
        LOG.info("KYC submission {} received, contentLength={}", id, request.getContentLengthLong());
        try {
            chain.doFilter(request, response);
        } catch (ServletException | IOException | RuntimeException failure) {
            LOG.warn("KYC submission {} interrupted, failure={}, durationMs={}",
                    id, failure.getClass().getSimpleName(), TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started));
            throw failure;
        }
        LOG.info("KYC submission {} finished, httpStatus={}, durationMs={}",
                id, response.getStatus(), TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started));
    }
}
