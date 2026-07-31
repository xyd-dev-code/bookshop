package com.bookshop.common.result;

import lombok.Getter;

/**
 * 业务状态码枚举。code 分段:
 * <ul>
 *     <li>0           — 成功</li>
 *     <li>1xxxx       — 客户端/参数错误</li>
 *     <li>2xxxx       — 鉴权/权限错误</li>
 *     <li>3xxxx       — 第三方服务错误</li>
 *     <li>5xxxx       — 系统/服务器错误</li>
 * </ul>
 * 各阶段需要新增状态码时,直接在此枚举里追加条目。
 */
@Getter
public enum ResultCode {

    SUCCESS(0, "ok"),

    // ---- 1xxxx 客户端参数错 ----
    BAD_REQUEST(10001, "请求参数错误"),
    PARAM_MISSING(10002, "缺少必要参数"),
    PARAM_INVALID(10003, "参数格式不合法"),
    NOT_FOUND(10004, "资源不存在"),
    DUPLICATE(10005, "资源已存在"),

    // ---- 2xxxx 鉴权错 ----
    UNAUTHORIZED(20001, "未登录或登录已失效"),
    TOKEN_EXPIRED(20002, "登录已过期,请重新登录"),
    FORBIDDEN(20003, "无权限访问"),
    USER_DISABLED(20004, "账号已被禁用"),
    BAD_CREDENTIALS(20005, "邮箱或密码错误"),

    // ---- 3xxxx 第三方错(支付/物流/OSS 等) ----
    THIRD_PARTY_ERROR(30001, "第三方服务异常"),
    PAY_TIMEOUT(30002, "支付超时"),
    REFUND_FAIL(30003, "退款失败"),

    // ---- 5xxxx 系统错 ----
    INTERNAL_ERROR(50000, "系统繁忙,请稍后再试"),
    DB_ERROR(50001, "数据库异常"),
    CACHE_ERROR(50002, "缓存异常"),
    MQ_ERROR(50003, "消息队列异常"),
    SEARCH_ERROR(50004, "搜索引擎异常"),
    LOCK_FAIL(50010, "资源占用中,请重试"),

    // ---- 业务错(可被各模块继续扩展,放在 6xxxx 段) ----
    STOCK_NOT_ENOUGH(60001, "库存不足"),
    ORDER_STATUS_INVALID(60002, "订单状态不允许该操作"),
    CART_EMPTY(60003, "购物车为空"),
    ADDRESS_NOT_FOUND(60004, "收货地址不存在"),
    COUPON_INVALID(60005, "优惠券不可用"),
    PAY_PRICE_MISMATCH(60006, "实付金额与订单不一致"),
    ORDER_ALREADY_PAID(60007, "订单已支付");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public static ResultCode byCode(int code) {
        for (ResultCode rc : values()) {
            if (rc.code == code) {
                return rc;
            }
        }
        return INTERNAL_ERROR;
    }
}
