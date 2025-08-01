package com.easygame.chatroom.authservice.storage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.sql.Timestamp;


@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("oauth_role")
public class OauthRole extends BaseEntity{

    /**
     * PK主键
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 角色标签
     */
    private String label;

    /**
     * OAuth角色类型
     */
    private String roleCode;

}