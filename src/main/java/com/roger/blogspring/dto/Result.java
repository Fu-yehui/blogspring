package com.roger.blogspring.dto;

import com.roger.blogspring.constant.ErrorCode;
import lombok.Data;

@Data
public class Result<T> {
    private int code;
    private String message;
    private T data;

    public Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }


    public static <T> Result<T> success(String message,T data) {
        return new Result<>(200,message,data);
    }
    public static <T> Result<T> error(int code,String message) {
        return new Result<>(code,message,null);
    }
    public static <T> Result<T> error(String message) {
        return new Result<>(-1,message,null);
    }
    public static <T> Result<T> error(String message,T data) {
        return new Result<>(-1,message,data);
    }
    public static <T> Result<T> error(ErrorCode errorCode, T data) {
        return new Result<>(errorCode.getCode(),errorCode.getMsg(),data);
    }
}
