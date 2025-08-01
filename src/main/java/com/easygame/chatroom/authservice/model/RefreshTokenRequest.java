package com.easygame.chatroom.authservice.model;

import lombok.Data;

@Data
public class RefreshTokenRequest {
    private String refreshToken;
}
