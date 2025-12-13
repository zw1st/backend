package ru.ulstu.is.server.security.mvc;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationTrustResolver;
import org.springframework.security.authentication.AuthenticationTrustResolverImpl;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolderStrategy;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.access.AccessDeniedHandlerImpl;
import org.springframework.security.web.util.ThrowableAnalyzer;
import org.springframework.util.StringUtils;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.ulstu.is.server.configuration.Constants;

public class AccessDeniedInterceptor implements Filter {
    private final Logger logger = LoggerFactory.getLogger(AccessDeniedInterceptor.class);
    private final SecurityContextHolderStrategy securityContextHolderStrategy = SecurityContextHolder
            .getContextHolderStrategy();
    private final AuthenticationTrustResolver authenticationTrustResolver = new AuthenticationTrustResolverImpl();
    private final AccessDeniedHandler accessDeniedHandler = new AccessDeniedHandlerImpl();
    private final ThrowableAnalyzer throwableAnalyzer = new DefaultThrowableAnalyzer();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        doFilter((HttpServletRequest) request, (HttpServletResponse) response, chain);
    }

    public void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        try {
            final Authentication authentication = this.securityContextHolderStrategy.getContext().getAuthentication();
            final boolean isAnonymous = this.authenticationTrustResolver.isAnonymous(authentication);
            if (!isAnonymous && isLoginPage(request.getRequestURI())) {
                throw new AccessDeniedException("Access denied");
            }
            chain.doFilter(request, response);
        } catch (Exception ex) {
            final Throwable[] causeChain = this.throwableAnalyzer.determineCauseChain(ex);
            final AccessDeniedException securityException = (AccessDeniedException) this.throwableAnalyzer
                    .getFirstThrowableOfType(AccessDeniedException.class, causeChain);
            if (securityException == null) {
                rethrow(ex);
            }
            if (response.isCommitted()) {
                throw new ServletException("Unable to handle the Spring Security Exception "
                        + "because the response is already committed.", ex);
            }
            handleAccessDeniedException(request, response, securityException);
        }
    }

    private boolean isLoginPage(String requestURI) {
        return StringUtils.hasText(requestURI)
                && (requestURI.equals(Constants.LOGIN_URL) || requestURI.startsWith(Constants.LOGIN_URL + "/"));
    }

    private void handleAccessDeniedException(HttpServletRequest request, HttpServletResponse response,
            AccessDeniedException exception) throws ServletException, IOException {

        final Authentication authentication = this.securityContextHolderStrategy.getContext().getAuthentication();
        final boolean isAnonymous = this.authenticationTrustResolver.isAnonymous(authentication);
        if (isAnonymous) {
            if (logger.isTraceEnabled()) {
                logger.trace("Sending {} to authentication entry point since access is denied", authentication);
            }
            rethrow(exception);
        } else {
            if (logger.isTraceEnabled()) {
                logger.trace("Sending {} to access denied handler since access is denied", authentication);
            }
            this.accessDeniedHandler.handle(request, response, exception);
        }
    }

    private void rethrow(Exception ex) throws ServletException {
        // Rethrow ServletExceptions and RuntimeExceptions as-is
        if (ex instanceof ServletException sx) {
            throw sx;
        }
        if (ex instanceof RuntimeException rx) {
            throw rx;
        }
        // Wrap other Exceptions. This shouldn't actually happen
        // as we've already covered all the possibilities for doFilter
        throw new RuntimeException(ex);
    }

    private static final class DefaultThrowableAnalyzer extends ThrowableAnalyzer {

        @Override
        protected void initExtractorMap() {
            super.initExtractorMap();
            registerExtractor(ServletException.class, throwable -> {
                ThrowableAnalyzer.verifyThrowableHierarchy(throwable, ServletException.class);
                return ((ServletException) throwable).getRootCause();
            });
        }

    }
}
