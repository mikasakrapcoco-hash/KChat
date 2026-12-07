package krap.com.common.exception;

import krap.com.common.ApiResponse;
import krap.com.domain.enums.ResultCode;
import krap.com.common.filter.TraceFilter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusiness(BusinessException ex, WebRequest request) {
        // 预期业务失败通常不需要打印完整堆栈。
        if (ex.getHttpStatus().is5xxServerError()) {
            log.error("业务执行失败，traceId={}，code={}", traceId(request), ex.getCode(), ex);
        } else {
            log.info("业务请求未完成，traceId={}，code={}", traceId(request), ex.getCode());
        }
        return ResponseEntity.status(ex.getHttpStatus())
                .body(ApiResponse.failure(ex.getCode(), ex.getMessage(), traceId(request)));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpected(Exception ex, WebRequest request) {
        // 完整异常留在服务端，不直接返回 ex.getMessage()。
        log.error("请求处理发生未预期异常，traceId={}", traceId(request), ex);

        return ResponseEntity.status(ResultCode.SYSTEM_ERROR.getHttpStatus())
                .body(ApiResponse.failure(ResultCode.SYSTEM_ERROR.getCode(),
                        ResultCode.SYSTEM_ERROR.getMessage(), traceId(request)));
    }

    /** Spring MVC 已确定状态和协议响应头；在最终生成响应时统一响应体。 */
    @Override
    protected ResponseEntity<Object> createResponseEntity(Object body, HttpHeaders headers,
                                                          HttpStatusCode status, WebRequest request) {
        String code;
        String message;
        if (status.is5xxServerError()) {
            code = ResultCode.SYSTEM_ERROR.getCode();
            message = ResultCode.SYSTEM_ERROR.getMessage();
        } else if (status.value() == 400) {
            code = ResultCode.PARAM_INVALID.getCode();
            message = ResultCode.PARAM_INVALID.getMessage();
        } else {
            code = "HTTP_" + status.value();
            message = switch (status.value()) {
                case 404 -> "请求的资源不存在";
                case 405 -> "请求方法不支持";
                case 406 -> "不支持请求的响应格式";
                case 415 -> "请求内容类型不支持";
                default -> "请求无法处理";
            };
        }
        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.putAll(headers);
        responseHeaders.setContentType(MediaType.APPLICATION_JSON);
        return new ResponseEntity<>(ApiResponse.failure(code, message, traceId(request)),
                responseHeaders, status);
    }

    private String traceId(WebRequest request) {
        return (String) request.getAttribute(TraceFilter.TRACE_ID_KEY, WebRequest.SCOPE_REQUEST);
    }
}
