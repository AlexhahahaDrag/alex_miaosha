package com.alex.api.finance.gift.person.vo;

import com.alex.api.finance.gift.record.vo.GiftRecordInfoVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Accessors(chain = true)
@Schema(name = "GiftPersonProfileVo", description = "gift person profile")
public class GiftPersonProfileVo {

    private GiftPersonBusinessVo person;

    private List<GiftRecordInfoVo> records = new ArrayList<>();
}
