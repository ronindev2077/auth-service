package com.easygame.chatroom.authservice.storage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.sql.Timestamp;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@TableName("user")
public class User extends BaseEntity{

	/**
	 * PK主键
	 */
    @TableId(type = IdType.ASSIGN_UUID)
    private String id;

    /**
     * 租户号
     */
    private String tenant;

    /**
     * 帐号
     */
    private String username;

    /**
     * 密码
     */
    private String password;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 性别((1:男;2:女))
     */
    private Integer gender;

    /**
     * 用户头像
     */
    private String avatar;

    /**
     * 联系方式
     */
    private String mobile;

    /**
     * 用户邮箱
     */
    private String email;

    /**
     * 账户状态(0：禁用、1；启用)
     */
    private String enabled;



    /**
     * OAuth权限角色(OauthRole.id)
     */
    private String oauthRoleId;

    /**
     * 逻辑删除标识(0:未删除;1:已删除)
     */
    @TableLogic(value = "0", delval = "1")
    private Integer isDeleted;


}
