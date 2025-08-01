package com.easygame.chatroom.authservice.storage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.easygame.chatroom.authservice.storage.entity.OauthRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * OAuth角色資料表 Mapper接口
 *
 * */
@Mapper
public interface OauthRoleMapper extends BaseMapper<OauthRole> {

    @Select("select r.role_code " +
            "from user a, oauth_role r " +
            "where a.oauth_role_id = r.id " +
            "and a.username =  #{username}")
    List<String> listRole(@Param("username") String username);

}