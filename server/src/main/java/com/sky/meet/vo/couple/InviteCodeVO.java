package com.sky.meet.vo.couple;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 邀请码 VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InviteCodeVO {

    private String inviteCode;

    private LocalDateTime expireTime;

    /** 是否已过期 */
    private boolean expired;
}
