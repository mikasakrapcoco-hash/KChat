package krap.com.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import krap.com.common.ApiResponse;
import krap.com.common.filter.TraceFilter;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @GetMapping("/csrf")
    public ApiResponse<CsrfTokenResponse> csrf(CsrfToken token,
            HttpServletRequest request, HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
        return ApiResponse.success(new CsrfTokenResponse(token.getHeaderName(), token.getToken()),
                (String) request.getAttribute(TraceFilter.TRACE_ID_KEY));
    }

    public record CsrfTokenResponse(String headerName, String token) {}
}
