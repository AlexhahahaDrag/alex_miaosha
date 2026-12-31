package com.alex.finance.receiptCompare.service;

import com.alex.api.finance.receiptCompare.query.ReceiptQuery;
import com.alex.api.finance.receiptCompare.query.ReceiptUpdateReq;
import com.alex.api.finance.receiptCompare.vo.MonthlyStatVo;
import com.alex.api.finance.receiptCompare.vo.ReceiptDetailVo;
import com.alex.api.finance.receiptCompare.vo.ReceiptInfoVo;
import com.alex.api.finance.receiptCompare.vo.ReceiptPendingSummaryVo;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

public interface ReceiptService {

    ReceiptDetailVo upload(MultipartFile file, String receiptType, Long marketCardId);

    Page<ReceiptInfoVo> getPage(Long pageNum, Long pageSize, ReceiptQuery query);

    ReceiptDetailVo getDetail(Long id);

    ReceiptDetailVo update(Long id, ReceiptUpdateReq req);

    boolean delete(Long id);

    List<MonthlyStatVo> statsMonthly(LocalDateTime startTime, LocalDateTime endTime);

    ReceiptPendingSummaryVo pendingSummary();
}
