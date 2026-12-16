package web;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.ThreadContext;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;

@WebFilter("/*")
public class ErrorLoggingFilter implements Filter {
    private static final Logger logger = LogManager.getLogger(ErrorLoggingFilter.class);

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        String requestId = UUID.randomUUID().toString();
        httpResponse.setHeader("X-Request-ID", requestId);
        httpRequest.setAttribute("requestId", requestId);
        ThreadContext.put("requestId", requestId);
        try {
            chain.doFilter(request, response);
        } catch (IOException e) {
            logger.error("Request failed: {} {}", httpRequest.getMethod(), httpRequest.getRequestURI(), e);
            throw e;
        } catch (ServletException e) {
            logger.error("Request failed: {} {}", httpRequest.getMethod(), httpRequest.getRequestURI(), e);
            throw e;
        } catch (RuntimeException e) {
            logger.error("Unexpected request failure: {} {}",
                    httpRequest.getMethod(), httpRequest.getRequestURI(), e);
            throw e;
        } finally {
            ThreadContext.remove("requestId");
        }
    }

    @Override
    public void destroy() {
    }
}
