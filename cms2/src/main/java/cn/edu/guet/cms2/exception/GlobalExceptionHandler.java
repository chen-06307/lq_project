package cn.edu.guet.cms2.exception;

import cn.edu.guet.cms2.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(PermissionException.class)
    public Result<Object> handlePermissionException(PermissionException e) {
        // 返回 403 状态码（Forbidden）或业务约定的错误码
        return Result.fail(403, e.getMessage());
    }
    @ExceptionHandler(IllegalUserException.class)
    public Result<Object> handlePermissionException(IllegalUserException e) {
        // 返回 401 状态码（Unauthorized）或业务约定的错误码
        return Result.fail(401, e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public Result<Object> handleIllegalArgumentException(IllegalArgumentException e) {
        return Result.fail(400, e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public Result<Object> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.fail("服务器内部错误");
    }
}
