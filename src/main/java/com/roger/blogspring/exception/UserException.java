package com.roger.blogspring.exception;

import com.roger.blogspring.constant.ErrorCode;

public class UserException extends RuntimeException{

    private ErrorCode errorCode;
    public UserException(String message) {
        super(message);
    }
    public UserException(ErrorCode errorCode) {
        super(errorCode.getMsg());
        this.errorCode = errorCode;
    }

    public ErrorCode getLoginError() {
        return errorCode;
    }
}
