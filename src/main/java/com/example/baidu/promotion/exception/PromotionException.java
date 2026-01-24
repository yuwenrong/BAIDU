package com.example.baidu.promotion.exception;

/**
 * 促销业务异常类
 */
public class PromotionException extends RuntimeException {

    private final String errorCode;

    public PromotionException(String message) {
        super(message);
        this.errorCode = "PROMOTION_ERROR";
    }

    public PromotionException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public PromotionException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "PROMOTION_ERROR";
    }

    public PromotionException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}