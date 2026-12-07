package krap.com.security;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.config.Customizer;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
    AuthenticationEntryPoint authenticationEntryPoint(SecurityResponseWriter writer) {
        return (request, response, exception) ->
                writer.write(request, response, 401, "AUTH_REQUIRED", "请先登录");
    }

    @Bean
    AccessDeniedHandler accessDeniedHandler(SecurityResponseWriter writer) {
        return (request, response, exception) -> {
            if (exception instanceof CsrfException) {
                writer.write(request, response, 403, "CSRF_INVALID", "安全令牌缺失或无效");
            } else {
                writer.write(request, response, 403, "ACCESS_DENIED", "没有访问权限");
            }
        };
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http,
            AuthenticationEntryPoint entryPoint, AccessDeniedHandler deniedHandler) throws Exception {
        http
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                // 当前阶段尚未实现注销流程，避免启用默认的页面跳转行为。
                .logout(AbstractHttpConfigurer::disable)
                .requestCache(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .csrf(Customizer.withDefaults())
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint(entryPoint)
                        .accessDeniedHandler(deniedHandler))
                .authorizeHttpRequests(auth -> auth
                        // 仅允许容器内部错误分派；直接请求 /error 仍受保护。
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/auth/csrf").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/user/create").hasAuthority("user:create")
                        .requestMatchers(HttpMethod.POST, "/api/message/save").hasAuthority("message:send")
                        .anyRequest().authenticated());
        return http.build();
    }
}
