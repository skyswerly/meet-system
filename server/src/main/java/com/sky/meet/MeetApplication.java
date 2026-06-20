package com.sky.meet;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 遇见系统 — 启动类
 * <p>
 * {@code @MapperScan} 扫描 Mapper 接口，替代每个 Mapper 上的 {@code @Mapper} 注解。
 * {@code @EnableScheduling} 启用定时任务（纪念日提醒、OSS 清理）。
 *
 * @author skyswerly
 * @since 1.0.0
 */
@SpringBootApplication
@MapperScan("com.sky.meet.mapper")
@EnableScheduling
public class MeetApplication {

    public static void main(String[] args) {
        SpringApplication.run(MeetApplication.class, args);
    }
}
