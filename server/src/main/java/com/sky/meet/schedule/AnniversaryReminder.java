package com.sky.meet.schedule;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sky.meet.entity.Anniversary;
import com.sky.meet.entity.CoupleSpace;
import com.sky.meet.entity.SysUser;
import com.sky.meet.mapper.AnniversaryMapper;
import com.sky.meet.mapper.CoupleSpaceMapper;
import com.sky.meet.mapper.SysUserMapper;
import com.sky.meet.utils.DateUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class AnniversaryReminder {

    private final AnniversaryMapper anniversaryMapper;
    private final CoupleSpaceMapper coupleSpaceMapper;
    private final SysUserMapper sysUserMapper;
    private final JavaMailSender mailSender;

    @Scheduled(cron = "0 0 9 * * ?")
    public void remind() {
        log.info("纪念日提醒定时任务开始执行...");
        try {
            List<Anniversary> all = anniversaryMapper.selectList(
                    new LambdaQueryWrapper<Anniversary>()
                            .eq(Anniversary::getRemindEnabled, 1)
                            .eq(Anniversary::getRepeatYearly, 1));

            int sent = 0;
            for (Anniversary a : all) {
                long daysUntil = DateUtil.daysUntilNextAnniversary(a.getDate());
                if (daysUntil >= 0 && daysUntil <= a.getRemindBeforeDays()) {
                    sent += sendReminder(a, daysUntil);
                }
            }
            log.info("纪念日提醒任务完成，发送 {} 封邮件", sent);
        } catch (Exception e) {
            log.error("纪念日提醒任务异常", e);
        }
    }

    private int sendReminder(Anniversary a, long daysUntil) {
        int count = 0;
        try {
            CoupleSpace space = coupleSpaceMapper.selectById(a.getCoupleId());
            if (space == null) return 0;

            List<SysUser> users = sysUserMapper.selectList(
                    new LambdaQueryWrapper<SysUser>()
                            .eq(SysUser::getCoupleId, a.getCoupleId())
                            .isNotNull(SysUser::getEmail)
                            .ne(SysUser::getEmail, ""));

            for (SysUser user : users) {
                SimpleMailMessage msg = new SimpleMailMessage();
                msg.setTo(user.getEmail());
                msg.setSubject("遇见 — 纪念日提醒");
                String daysLabel = daysUntil == 0 ? "就是今天！" : "还有 " + daysUntil + " 天";
                msg.setText(String.format(
                        "亲爱的 %s：\n\n「%s」%s (%s)\n\n别忘了这个特别的日子 💕\n\n— 遇见系统",
                        user.getNickname() != null ? user.getNickname() : user.getUsername(),
                        a.getTitle(), daysLabel, a.getDate()));
                mailSender.send(msg);
                count++;
            }
        } catch (Exception e) {
            log.warn("发送纪念日提醒邮件失败: {}", e.getMessage());
        }
        return count;
    }
}
