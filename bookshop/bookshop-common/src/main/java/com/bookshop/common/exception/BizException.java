package com.bookshop.common.exception;

import com.bookshop.common.result.ResultCode;
import lombok.Getter;

/**
 * 业务异常。抛出时携带 ResultCode,会被 GlobalExceptionHandler 转为 Result.fail(...)。
 */
@Getter
public class BizException extends RuntimeException {

    private final ResultCode resultCode;

    public BizException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.resultCode = resultCode;
    }

    public BizException(ResultCode resultCode, String detail) {
        super(detail);
        this.resultCode = resultCode;
    }

    public BizException(String detail) {
        super(detail);
        this.resultCode = ResultCode.INTERNAL_ERROR;
    }

    public static BizException of(ResultCode rc) {
        return new BizException(rc);
    }

    public static BizException of(ResultCode rc, String detail) {
        return new BizException(rc, detail);
    }

    /** 用于快速抛"参数错误 + 自定义消息"。 */
    public static BizException badRequest(String detail) {
        return new BizException(ResultCode.BAD_REQUEST, detail);
    }

    public static BizException notFound(String detail) {
        return new BizException(ResultCode.NOT_FOUND, detail);
    }

    public static BizException unauthorized(String detail) {
        return new BizException(ResultCode.UNAUTHORIZED, detail);
    }
}
