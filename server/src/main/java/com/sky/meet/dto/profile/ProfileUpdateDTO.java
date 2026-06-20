package com.sky.meet.dto.profile;

import lombok.Data;

/**
 * 个人中心修改请求
 */
@Data
public class ProfileUpdateDTO {

    private String nickname;

    private String avatarUrl;

    private String email;
}
