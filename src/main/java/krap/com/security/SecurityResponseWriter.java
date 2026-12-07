package krap.com.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import krap.com.common.ApiResponse;
import krap.com.common.filter.TraceFilter;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** 过滤器链不经过 MVC 响应转换器，需要在这里直接输出 JSON。 */
@Component
public class SecurityResponseWriter {
    private final JsonMapper jsonMapper;

    public SecurityResponseWriter(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    public void write(HttpServletRequest request, HttpServletResponse response,
                      int status, String code, String message) throws IOException {
        if (response.isCommitted()) {
            return;
        }
        response.setStatus(status);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setHeader("Cache-Control", "no-store");
        String traceId = (String) request.getAttribute(TraceFilter.TRACE_ID_KEY);
        response.getWriter().write(jsonMapper.writeValueAsString(
                ApiResponse.failure(code, message, traceId)));
    }
}
