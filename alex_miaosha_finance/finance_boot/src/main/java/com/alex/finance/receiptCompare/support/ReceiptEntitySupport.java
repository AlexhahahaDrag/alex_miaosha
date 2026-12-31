package com.alex.finance.receiptCompare.support;

import com.alex.common.common.BaseEntity;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;

import java.time.LocalDateTime;

/**
 * BaseEntity 使用 @Data 而非 @Accessors(chain=true)，其 setter 返回 void。
 * 统一在此填充基础字段，避免子类链式调用在 setId/setCreator 处中断。
 */
public final class ReceiptEntitySupport {

    private ReceiptEntitySupport() {
    }

    public static <T extends BaseEntity<?>> T init(T entity, Long userId, LocalDateTime now) {
        entity.setId(IdWorker.getId());
        entity.setCreator(userId);
        entity.setCreateTime(now);
        entity.setUpdater(userId);
        entity.setUpdateTime(now);
        entity.setOperator(userId);
        entity.setOperateTime(now);
        entity.setIsDelete(0);
        return entity;
    }

    public static <T extends BaseEntity<?>> T touch(T entity, Long userId, LocalDateTime now) {
        entity.setUpdater(userId);
        entity.setUpdateTime(now);
        entity.setOperator(userId);
        entity.setOperateTime(now);
        return entity;
    }
}
