package com.sky.meet.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 系统用户表 (sys_user)
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class SysUser extends BaseEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 用户名（唯一不可重复） */
    private String username;

    /** BCrypt 加密密文 — 禁止序列化到前端，禁止出现在日志中 */
    @JsonIgnore
    @ToString.Exclude
    private String password;

    /** 展示昵称 */
    private String nickname;

    /** 头像 OSS URL */
    private String avatarUrl;

    /** 性别: 0-未知 1-男 2-女 */
    private Integer gender;

    /** 绑定状态: 0-未绑定 1-已绑定 */
    private Integer bindStatus;

    /** 所属情侣空间 ID（未绑定时为 null） */
    private Long coupleId;

    /** 情侣空间内角色: null-未绑定 1-男生 2-女生 */
    private Integer roleInCouple;

    /** 邮箱（纪念日提醒用） */
    private String email;
}
