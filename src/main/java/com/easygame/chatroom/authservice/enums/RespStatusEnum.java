package com.easygame.chatroom.authservice.enums;

public enum RespStatusEnum {

    SUCCESS(0, "成功"),
    FAILURE(1, "失敗");

    public int status;

    public String desc;

    RespStatusEnum(Integer status, String desc) {
        this.status = status;
        this.desc = desc;
    }
}
