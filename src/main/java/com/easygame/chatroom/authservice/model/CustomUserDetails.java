package com.easygame.chatroom.authservice.model;

import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

@Data
public class CustomUserDetails implements UserDetails {

    private String username;
    private String password;
    private String uid;     //额外字段：用户id
    private String email;   //额外字段：用户信箱
    private String mobile;  //额外字段；用户电话
    private String tenant;  //额外字段：租户(商户)号
    private Collection<? extends GrantedAuthority> authorities;

    public CustomUserDetails(String username, String password, String uid, String email, String mobile, String tenant,Collection<? extends GrantedAuthority> authorities) {
        this.username = username;
        this.password = password;
        this.uid = uid;
        this.email = email;
        this.mobile = mobile;
        this.tenant = tenant;
        this.authorities = authorities;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
