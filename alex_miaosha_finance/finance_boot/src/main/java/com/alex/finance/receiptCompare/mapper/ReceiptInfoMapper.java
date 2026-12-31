package com.alex.finance.receiptCompare.mapper;

import com.alex.api.finance.receiptCompare.query.ReceiptQuery;
import com.alex.api.finance.receiptCompare.vo.MonthlyStatVo;
import com.alex.api.finance.receiptCompare.vo.ReceiptInfoVo;
import com.alex.api.finance.receiptCompare.vo.ReceiptPendingSummaryVo;
import com.alex.api.user.annotation.DataPermission;
import com.alex.finance.receiptCompare.entity.ReceiptInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface ReceiptInfoMapper extends BaseMapper<ReceiptInfo> {

    @DataPermission(table = "receipt_info_t", alias = "r", field = "user_id")
    Page<ReceiptInfoVo> getPage(@Param("page") Page<ReceiptInfoVo> page, @Param("query") ReceiptQuery query);

    @DataPermission(table = "receipt_info_t", alias = "r", field = "user_id")
    ReceiptInfoVo getScoped(@Param("id") Long id);

    @DataPermission(table = "receipt_info_t", alias = "r", field = "user_id")
    List<ReceiptInfo> listEntities(@Param("query") ReceiptQuery query);

    @DataPermission(table = "receipt_info_t", alias = "r", field = "user_id")
    List<MonthlyStatVo> statsMonthly(@Param("startTime") java.time.LocalDateTime startTime,
                                     @Param("endTime") java.time.LocalDateTime endTime);

    /** 待处理角标汇总：明细关联同时约束 i.user_id = r.user_id，避免子查询绕过数据权限。 */
    @DataPermission(table = "receipt_info_t", alias = "r", field = "user_id")
    ReceiptPendingSummaryVo pendingSummary();

    /** 内部查询：仅传当前登录 userId 与图片 hash，用于上传幂等。 */
    ReceiptInfo findByUserAndImageHash(@Param("userId") Long userId, @Param("imageHash") String imageHash);

    /** 事务内行锁：调用方须先完成数据权限断言。 */
    ReceiptInfo lockById(@Param("id") Long id);

    int updateFileInfoId(@Param("id") Long id,
                         @Param("userId") Long userId,
                         @Param("fileInfoId") Long fileInfoId,
                         @Param("operator") Long operator,
                         @Param("now") LocalDateTime now);

    /** 作废删除并偏移 image_hash 释放唯一键占用。 */
    int logicalDeleteWithHashOffset(@Param("id") Long id,
                                    @Param("userId") Long userId,
                                    @Param("imageHash") String imageHash,
                                    @Param("operator") Long operator,
                                    @Param("now") LocalDateTime now);
}
