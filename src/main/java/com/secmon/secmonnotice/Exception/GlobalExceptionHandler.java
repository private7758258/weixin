package com.secmon.secmonnotice.Exception;
import com.secmon.secmonnotice.common.Result;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.dao.DuplicateKeyException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public Result<Object> illegalArgumentException(IllegalArgumentException e) {
        return Result.error(400, e.getMessage());
    }

    @ExceptionHandler(BusinessException.class)
    public Result<Object> businessException(BusinessException e) {
        return Result.error(500, e.getMessage());
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public Result<Object> duplicateKeyException(DuplicateKeyException e) {
        return Result.error(400, "数据已存在，请稍后再试");
    }

    @ExceptionHandler(Exception.class)
    public Result<Object> exception(Exception e) {
        System.out.println(e.getMessage());
        return Result.error(500, "服务器内部错误");
    }
}
