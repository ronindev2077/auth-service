package com.easygame.chatroom.authservice.storage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easygame.chatroom.authservice.storage.entity.User;
import com.easygame.chatroom.authservice.storage.provider.DynamicSqlProvider;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.SelectProvider;

@Mapper
public interface UserMapper extends BaseMapper<User> {

	/**
     * 查询账户账号密码
     *
     * @param username 账号
     * @return 账户
     */
    @SelectProvider(type = DynamicSqlProvider.class, method = "getAccountSql")
    User getByAccount(@Param("tableName") String tableName, @Param("username") String username);
}