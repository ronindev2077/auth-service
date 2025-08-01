package com.easygame.chatroom.authservice.enums;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Accessors(chain = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RespData<T> implements Serializable {

    @Getter
    private int code;

    @Getter
    private String msg;

    @Getter
    private T data;

    public RespData(T data) {
        this.code = ResultCode.SUCCESS.code();
        this.msg =  ResultCode.SUCCESS.msg();
        this.data = data;
    }

    public RespData(BaseEnum baseEnum) {
        this.code = baseEnum.getCode();
        this.msg = baseEnum.getMsg();
    }

    public RespData(BaseEnum baseEnum, T data) {
        this.code = baseEnum.getCode();
        this.msg = baseEnum.getMsg();
        this.data = data;
    }

    public RespData(BaseEnum baseEnum, String msg, T data) {
        this.code =  baseEnum.getCode();
        this.msg = msg;
        this.data = data;
    }

    public static <T> RespData<T> succeed() {
        return succeedWith(ResultCode.SUCCESS, ResultCode.SUCCESS.msg(),null);
    }

    public static <T> RespData<T> succeed(String msg) {
        return succeedWith(ResultCode.SUCCESS, msg, null);
    }

    public static <T> RespData<T> succeedData(T data) {
        return succeedWith(ResultCode.SUCCESS, ResultCode.SUCCESS.msg(), data);
    }

    public static <T> RespData<T> succeedWith(BaseEnum baseEnum, String msg, T data) {
        return new RespData(baseEnum, msg, data);
    }

    public static <T> RespData<T> failed() {
        return failedWith(ResultCode.FAIL, ResultCode.FAIL.msg(), null);
    }

    public static <T> RespData<T> failed(BaseEnum baseEnum) {
        return failedWith(baseEnum, baseEnum.getMsg(), null);
    }

    public static <T> RespData<T> failed(BaseEnum baseEnum, String msg) {
        return failedWith(baseEnum, msg, null);
    }

    public static <T> RespData<T> failed(BaseEnum baseEnum, T data) {
        return failedWith(baseEnum, baseEnum.getMsg(), data);
    }

    public static <T> RespData<T> failedWith(BaseEnum baseEnum, String msg, T data) {
        return new RespData(baseEnum, msg, data);
    }

}
