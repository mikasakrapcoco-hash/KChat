package krap.com.common.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/** 为当前同步 HTTP 请求建立追踪信息，不承担身份认证。 */
@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class TraceFilter extends OncePerRequestFilter {

    public static final String TRACE_ID_KEY = "traceId";
    public static final String TRACE_ID_HEADER = "X-Trace-Id";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // 在应用入口生成，避免直接信任客户端提供的追踪标识。
        String traceId = UUID.randomUUID().toString().replace("-", "");
        String previousTraceId = MDC.get(TRACE_ID_KEY);
        long startedAt = System.nanoTime();

        request.setAttribute(TRACE_ID_KEY, traceId);
        response.setHeader(TRACE_ID_HEADER, traceId);
        MDC.put(TRACE_ID_KEY, traceId);

        try {
            log.info("请求进入 method={} traceId={}", request.getMethod(), traceId);
            // 交给后面的过滤器，最终进入 Controller。
            filterChain.doFilter(request, response);
        } finally {
            try {
                long elapsedMs = (System.nanoTime() - startedAt) / 1_000_000;
                // 这里只表示当前分派结束，不推断最终 HTTP 状态。
                log.info("请求分派结束 method={} traceId={} elapsedMs={}", request.getMethod(), traceId, elapsedMs);
            } finally {
                // 容器会复用线程，必须清理当前请求写入的 MDC。
                if (previousTraceId == null) {
                    MDC.remove(TRACE_ID_KEY);
                } else {
                    MDC.put(TRACE_ID_KEY, previousTraceId);
                }
            }
        }
    }
}
