package com.roger.blogspring.exception;

import com.roger.blogspring.constant.ErrorCode;
import com.roger.blogspring.dto.Result;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserException.class)
    public <T> Result<T> handleUserNotFoundException(UserException e) {
        return e.getLoginError() != null ? Result.error(e.getLoginError().getCode(), e.getLoginError().getMsg()) : Result.error(e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException e) {
        Map<String, String> errorMap = new HashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(fieldError -> errorMap.put(fieldError.getField(), fieldError.getDefaultMessage()));
        return Result.error(ErrorCode.VALIDATION_ERROR, errorMap);
    }
    @ExceptionHandler(Exception.class)
    public <T> Result<T> handleException(Exception e) {
        System.err.println(e.getMessage());
        return Result.error(ErrorCode.INTERNAL_ERROR.getCode(), ErrorCode.INTERNAL_ERROR.getMsg()) ;
    }
}
