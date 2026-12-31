package com.alex.finance.receiptCompare.service;

import com.alex.api.finance.receiptCompare.query.PendingConfirmReq;
import com.alex.api.finance.receiptCompare.vo.PendingItemVo;

import java.util.List;

public interface ReceiptItemService {

    List<PendingItemVo> listPending(Integer limit);

    int confirm(PendingConfirmReq req);
}
