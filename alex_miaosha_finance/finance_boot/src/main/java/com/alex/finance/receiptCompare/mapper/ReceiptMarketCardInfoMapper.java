package com.alex.finance.receiptCompare.mapper;

import com.alex.api.user.annotation.DataPermission;
import com.alex.finance.receiptCompare.entity.ReceiptMarketCardInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface ReceiptMarketCardInfoMapper extends BaseMapper<ReceiptMarketCardInfo> {

    /** 数据权限：私有表列表/详情必须走挂注解的自定义方法。 */
    @DataPermission(table = "receipt_market_card_info_t", alias = "c", field = "user_id")
    List<ReceiptMarketCardInfo> listScoped(@Param("keyword") String keyword);

    @DataPermission(table = "receipt_market_card_info_t", alias = "c", field = "user_id")
    ReceiptMarketCardInfo getScoped(@Param("id") Long id);

    /** 内部精确查询：仅传当前登录 userId，用于别名归一与幂等判断。 */
    ReceiptMarketCardInfo findByUserAndName(@Param("userId") Long userId, @Param("marketName") String marketName);

    List<ReceiptMarketCardInfo> findByUserAndNames(@Param("userId") Long userId, @Param("names") List<String> names);

    /** 事务内行锁：调用方须先完成数据权限断言，并校验返回记录 userId 与当前用户一致。 */
    ReceiptMarketCardInfo lockById(@Param("id") Long id);

    int updateBalance(@Param("id") Long id,
                      @Param("userId") Long userId,
                      @Param("balance") BigDecimal balance,
                      @Param("operator") Long operator,
                      @Param("now") LocalDateTime now);
}
