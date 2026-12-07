package krap.com.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ResultCode {

    SYSTEM_ERROR("-1", "系统异常请联系管理员处理", HttpStatus.INTERNAL_SERVER_ERROR),

    USER_EXITS("0001", "用户已存在", HttpStatus.CONFLICT),
    USERNAME_NULL("0002", "用户姓名不能为空", HttpStatus.BAD_REQUEST),
    USER_CREATE_ERROR("0003", "创建用户失败", HttpStatus.INTERNAL_SERVER_ERROR),
    MESSAGE_SAVE_FAIL("0004", "信息插入失败", HttpStatus.INTERNAL_SERVER_ERROR),
    PARAM_INVALID("PARAM_INVALID", "请求参数不合法", HttpStatus.BAD_REQUEST);

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;
}
