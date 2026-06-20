package com.sky.meet.schedule;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sky.meet.entity.OssFileRecord;
import com.sky.meet.mapper.OssFileRecordMapper;
import com.sky.meet.utils.OssUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OssCleanupJob {

    private final OssFileRecordMapper ossFileRecordMapper;
    private final OssUtil ossUtil;

    @Scheduled(cron = "0 0 3 * * ?")
    public void cleanOrphanFiles() {
        log.info("OSS 孤立文件清理任务开始执行...");
        try {
            LocalDateTime cutoff = LocalDateTime.now().minusDays(7);
            List<OssFileRecord> orphans = ossFileRecordMapper.selectList(
                    new LambdaQueryWrapper<OssFileRecord>()
                            .eq(OssFileRecord::getIsOrphan, 1)
                            .lt(OssFileRecord::getCreatedAt, cutoff));

            int deleted = 0;
            long totalSize = 0;
            for (OssFileRecord record : orphans) {
                try {
                    ossUtil.delete(record.getOssKey());
                    ossFileRecordMapper.deleteById(record.getId());
                    totalSize += (record.getFileSize() != null ? record.getFileSize() : 0);
                    deleted++;
                } catch (Exception e) {
                    log.warn("删除孤立 OSS 文件失败: key={}, error={}",
                            record.getOssKey(), e.getMessage());
                }
            }
            log.info("OSS 清理任务完成 — 删除 {} 个文件，释放 {} 字节", deleted, totalSize);
        } catch (Exception e) {
            log.error("OSS 清理任务异常", e);
        }
    }
}
