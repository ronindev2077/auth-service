package com.easygame.chatroom.authservice.model;

import lombok.Data;

@Data
public class AuthenticationRequest {

    /**
     * 账号
     */
    private String username;

    /**
     * 密码
     */
    private String password;
}
