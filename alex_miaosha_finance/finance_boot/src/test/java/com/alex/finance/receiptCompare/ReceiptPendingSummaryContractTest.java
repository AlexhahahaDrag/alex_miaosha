package com.alex.finance.receiptCompare;

import com.alex.api.finance.receiptCompare.vo.ReceiptPendingSummaryVo;
import com.alex.api.user.annotation.DataPermission;
import com.alex.finance.receiptCompare.mapper.ReceiptInfoMapper;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReceiptPendingSummaryContractTest {

    private String readMapperXml() throws Exception {
        ClassPathResource resource = new ClassPathResource(
                "com/alex/finance/receiptCompare/mapper/ReceiptInfoMapper.xml");
        return new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
    }

    @Test
    void pendingSummaryMustBeDataPermissionScoped() throws Exception {
        java.lang.reflect.Method method = ReceiptInfoMapper.class.getMethod("pendingSummary");
        DataPermission annotation = method.getAnnotation(DataPermission.class);
        assertNotNull(annotation, "待处理汇总必须挂 @DataPermission");
        assertEquals("receipt_info_t", annotation.table());
        assertEquals("r", annotation.alias());
        assertEquals("user_id", annotation.field());

        String xml = readMapperXml();
        int start = xml.indexOf("<select id=\"pendingSummary\"");
        assertTrue(start > 0, "缺少 pendingSummary SQL");
        int end = xml.indexOf("</select>", start);
        String sql = xml.substring(start, end);
        assertTrue(sql.contains("i.user_id = r.user_id"), "明细 JOIN 必须约束与 r 同用户，防止绕过数据权限");
        assertTrue(sql.contains("COUNT(DISTINCT CASE"), "待处理小票数必须去重，避免明细行膨胀");
    }

    @Test
    void pendingOnlySubqueryMustBeUserCorrelated() throws Exception {
        String xml = readMapperXml();
        int start = xml.indexOf("query.pendingOnly");
        assertTrue(start > 0, "缺少 pendingOnly 筛选条件");
        int end = xml.indexOf("</sql>", start);
        String sql = xml.substring(start, end);
        assertTrue(sql.contains("i.user_id = r.user_id"), "待归一 EXISTS 子查询必须关联 r.user_id");
    }

    @Test
    void summaryVoDefaultCountsAreZero() {
        ReceiptPendingSummaryVo vo = new ReceiptPendingSummaryVo();
        assertEquals(0L, vo.getDiffCount());
        assertEquals(0L, vo.getPendingCount());
        assertEquals(0L, vo.getUnmatchedItemCount());
        assertEquals(0L, vo.getPendingReceiptCount());
    }
}
