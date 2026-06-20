package com.sky.meet.interceptor;

import com.baomidou.mybatisplus.extension.plugins.handler.DataPermissionHandler;
import com.baomidou.mybatisplus.extension.plugins.inner.DataPermissionInterceptor;
import com.sky.meet.security.SecurityContextHolder;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.expression.operators.relational.EqualsTo;
import net.sf.jsqlparser.schema.Column;

import java.util.Set;

/**
 * 数据隔离拦截器 — 基于 MyBatis-Plus 的 {@link DataPermissionInterceptor}
 * <p>
 * 全局拦截所有 SQL，在 WHERE 条件中自动追加 {@code couple_id = 当前用户空间ID}，
 * 从 {@link SecurityContextHolder} 读取当前登录用户的情侣空间 ID。
 * <p>
 * 仅对含 {@code couple_id} 列的表生效，避免对系统表（如 couple_space）误加过滤条件。
 */
@Slf4j
public class DataScopeInterceptor extends DataPermissionInterceptor {

    /**
     * 不含 couple_id 列的表/实体名（小写）— 不对其追加数据隔离条件
     * <p>
     * 匹配 mappedStatementId（包含 Mapper 接口全限定名），
     * 因此同时包含表名和对应的 Java 驼峰变体。
     */
    private static final Set<String> TABLES_WITHOUT_COUPLE_ID = Set.of(
            "couple_space", "couplespace",   // couple_space 表 ↔ CoupleSpaceMapper
            "diary_image", "diaryimage"       // diary_image 表 ↔ DiaryImageMapper
    );

    public DataScopeInterceptor() {
        super(new MeetDataPermissionHandler());
    }

    /**
     * 数据权限处理器 — 动态拼接 couple_id 条件
     */
    private static class MeetDataPermissionHandler implements DataPermissionHandler {

        @Override
        public Expression getSqlSegment(Expression where, String mappedStatementId) {
            Long coupleId = SecurityContextHolder.getCoupleId();
            if (coupleId == null) {
                return where;
            }

            // 从 mappedStatementId 提取 mapper 接口名判断是否需要隔离
            // mappedStatementId 格式: com.sky.meet.mapper.CoupleSpaceMapper.selectById
            if (shouldSkip(mappedStatementId)) {
                return where;
            }

            EqualsTo dataScope = new EqualsTo();
            dataScope.setLeftExpression(new Column("couple_id"));
            dataScope.setRightExpression(new LongValue(coupleId));

            if (where == null) {
                return dataScope;
            }
            return new AndExpression(where, dataScope);
        }

        /**
         * 判断是否应跳过数据隔离
         */
        private boolean shouldSkip(String mappedStatementId) {
            if (mappedStatementId == null) return false;
            for (String table : TABLES_WITHOUT_COUPLE_ID) {
                if (mappedStatementId.toLowerCase().contains(table.toLowerCase())) {
                    return true;
                }
            }
            return false;
        }
    }
}
