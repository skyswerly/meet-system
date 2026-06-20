package com.sky.meet.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sky.meet.dto.anniversary.AnniversarySaveDTO;
import com.sky.meet.entity.Anniversary;
import com.sky.meet.enums.AnniversaryType;
import com.sky.meet.exception.BusinessException;
import com.sky.meet.mapper.AnniversaryMapper;
import com.sky.meet.service.AnniversaryService;
import com.sky.meet.vo.anniversary.AnniversaryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 纪念日服务实现
 */
@Service
@RequiredArgsConstructor
public class AnniversaryServiceImpl implements AnniversaryService {

    private final AnniversaryMapper anniversaryMapper;

    @Override
    @Transactional
    public AnniversaryVO create(Long coupleId, Long userId, AnniversarySaveDTO dto) {
        validateType(dto.getType());

        Anniversary entity = new Anniversary();
        entity.setCoupleId(coupleId);
        entity.setCreatedBy(userId);
        applyDto(entity, dto);
        anniversaryMapper.insert(entity);

        return toVO(entity);
    }

    @Override
    @Transactional
    public AnniversaryVO update(Long coupleId, Long userId, AnniversarySaveDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException("纪念日 ID 不能为空");
        }
        validateType(dto.getType());

        Anniversary entity = anniversaryMapper.selectById(dto.getId());
        if (entity == null || !entity.getCoupleId().equals(coupleId)) {
            throw BusinessException.notFound("纪念日");
        }

        applyDto(entity, dto);
        anniversaryMapper.updateById(entity);

        return toVO(entity);
    }

    @Override
    @Transactional
    public void delete(Long coupleId, Long anniversaryId) {
        Anniversary entity = anniversaryMapper.selectById(anniversaryId);
        if (entity == null || !entity.getCoupleId().equals(coupleId)) {
            throw BusinessException.notFound("纪念日");
        }
        anniversaryMapper.deleteById(anniversaryId);
    }

    @Override
    public List<AnniversaryVO> listByCouple(Long coupleId) {
        List<Anniversary> list = anniversaryMapper.selectList(
                new LambdaQueryWrapper<Anniversary>()
                        .eq(Anniversary::getCoupleId, coupleId)
                        .orderByAsc(Anniversary::getDate));

        return list.stream()
                .map(this::toVO)
                .sorted(Comparator.comparing(AnniversaryVO::getDaysUntil))
                .collect(Collectors.toList());
    }

    @Override
    public List<AnniversaryVO> listUpcoming(Long coupleId, int days) {
        LocalDate today = LocalDate.now();
        LocalDate deadline = today.plusDays(days);

        List<Anniversary> all = anniversaryMapper.selectList(
                new LambdaQueryWrapper<Anniversary>()
                        .eq(Anniversary::getCoupleId, coupleId));

        return all.stream()
                .map(this::toVO)
                .filter(vo -> vo.getDaysUntil() != null && vo.getDaysUntil() >= 0 && vo.getDaysUntil() <= days)
                .sorted(Comparator.comparing(AnniversaryVO::getDaysUntil))
                .collect(Collectors.toList());
    }

    @Override
    public AnniversaryVO getById(Long coupleId, Long anniversaryId) {
        Anniversary entity = anniversaryMapper.selectById(anniversaryId);
        if (entity == null || !entity.getCoupleId().equals(coupleId)) {
            throw BusinessException.notFound("纪念日");
        }
        return toVO(entity);
    }

    // ──────────────── 私有方法 ────────────────

    private void applyDto(Anniversary entity, AnniversarySaveDTO dto) {
        entity.setTitle(dto.getTitle());
        entity.setDate(dto.getDate());
        entity.setType(dto.getType());
        entity.setRepeatYearly(dto.getRepeatYearly() != null ? dto.getRepeatYearly() : 1);
        entity.setRemindBeforeDays(dto.getRemindBeforeDays() != null ? dto.getRemindBeforeDays() : 0);
        entity.setRemindEnabled(dto.getRemindEnabled() != null ? dto.getRemindEnabled() : 0);
        entity.setNotes(dto.getNotes());
    }

    private AnniversaryVO toVO(Anniversary entity) {
        LocalDate today = LocalDate.now();

        // 计算今年该纪念日的实际日期
        LocalDate anniversaryDate = entity.getDate();
        LocalDate thisYearDate = LocalDate.of(today.getYear(),
                anniversaryDate.getMonth(), anniversaryDate.getDayOfMonth());

        // 如果今年的已过，且设置了每年重复，则看明年的
        long daysUntil = ChronoUnit.DAYS.between(today, thisYearDate);
        if (daysUntil < 0 && entity.getRepeatYearly() == 1) {
            thisYearDate = thisYearDate.plusYears(1);
            daysUntil = ChronoUnit.DAYS.between(today, thisYearDate);
        }

        String typeDesc = "";
        try {
            typeDesc = AnniversaryType.valueOf(entity.getType()).getDesc();
        } catch (IllegalArgumentException ignored) {
            typeDesc = entity.getType();
        }

        return AnniversaryVO.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .date(entity.getDate())
                .type(entity.getType())
                .typeDesc(typeDesc)
                .repeatYearly(entity.getRepeatYearly())
                .remindBeforeDays(entity.getRemindBeforeDays())
                .remindEnabled(entity.getRemindEnabled())
                .notes(entity.getNotes())
                .createdBy(entity.getCreatedBy())
                .daysUntil(daysUntil)
                .thisYearDate(thisYearDate)
                .build();
    }

    private void validateType(String type) {
        try {
            AnniversaryType.valueOf(type);
        } catch (IllegalArgumentException e) {
            StringBuilder validTypes = new StringBuilder();
            for (AnniversaryType t : AnniversaryType.values()) {
                if (validTypes.length() > 0) validTypes.append(", ");
                validTypes.append(t.name());
            }
            throw new BusinessException("无效的纪念日类型: " + type + "，允许: " + validTypes);
        }
    }
}
