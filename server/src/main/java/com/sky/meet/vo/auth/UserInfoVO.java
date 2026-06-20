package com.sky.meet.vo.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户基本信息 VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoVO {

    private Long userId;

    private String username;

    private String nickname;

    private String avatarUrl;

    /** 性别: 0-未知 1-男 2-女 */
    private Integer gender;

    /** 绑定状态: 0-未绑定 1-已绑定 */
    private Integer bindStatus;

    /** 情侣空间 ID（未绑定时为 null） */
    private Long coupleId;

    /** 情侣空间内角色 */
    private Integer roleInCouple;

    private String email;
}
