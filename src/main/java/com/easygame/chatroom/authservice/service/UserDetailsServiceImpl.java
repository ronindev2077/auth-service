package com.easygame.chatroom.authservice.service;

import com.easygame.chatroom.authservice.enums.ResultCode;
import com.easygame.chatroom.authservice.exception.ServerException;
import com.easygame.chatroom.authservice.model.CustomUserDetails;
import com.easygame.chatroom.authservice.storage.entity.User;
import com.easygame.chatroom.authservice.storage.mapper.OauthRoleMapper;
import com.easygame.chatroom.authservice.storage.mapper.UserMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


@Service
@Slf4j
public class UserDetailsServiceImpl implements UserDetailsService {

    private static final String PATTERN = "^[a-zA-Z0-9]{5,12}$";

    @Resource
    UserMapper userMapper;

    @Resource
    OauthRoleMapper roleMapper;

    @Value("${oauth2.client.query-tableName}")
    String tableName;

    /**
     * 取得UserDetails
     * @param username
     * @return
     */
	@Override
    public UserDetails loadUserByUsername(String username) {
    	log.info("username：{}", username);
        //验证账号格式
        if (!username.matches(PATTERN)) {
            log.info("登入账号格式错误(a-zA-Z0-9) (5~12位数)：{}", username);
        	throw new ServerException(ResultCode.INVALID_PARAMETER);
        }

        //1.获取会员账号
        User user = userMapper.getByAccount(tableName, username);
        if (user == null) {
            log.info("账号：{}，查无此账号!!", username);
            throw new ServerException(ResultCode.INVALID_ACCOUNT);
        }

        //依据账号寻找对影的角色，后面用来判断用户是否可以使用API
        List<String> roleList = roleMapper.listRole(user.getUsername());
        List<SimpleGrantedAuthority> grantedList = new ArrayList<>();
        for (String role : roleList) {
            grantedList.add(new SimpleGrantedAuthority(role));
        }
        return new CustomUserDetails(user.getUsername(), user.getPassword(), user.getId(), user.getEmail(), user.getMobile(), user.getTenant(), grantedList);
    }

    /**
     * 依据账号获取账号信息
     */
    public User loadAccountByUsername(String username) {
        User user = userMapper.getByAccount(tableName, username);
        if (user == null) {
            log.info("账号：{}，查无此账号!!", username);
            throw new ServerException(ResultCode.INVALID_ACCOUNT);
        }
        return user;
    }

}