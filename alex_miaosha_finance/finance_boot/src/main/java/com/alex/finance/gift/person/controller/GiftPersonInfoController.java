package com.alex.finance.gift.person.controller;

import com.alex.api.finance.gift.person.query.GiftPersonQuery;
import com.alex.api.finance.gift.person.vo.GiftPersonBusinessVo;
import com.alex.api.finance.gift.person.vo.GiftPersonInfoVo;
import com.alex.api.finance.gift.person.vo.GiftPersonProfileVo;
import com.alex.api.finance.gift.person.vo.GiftPersonRelationOptionsVo;
import com.alex.api.finance.gift.person.vo.GiftPersonSummaryVo;
import com.alex.base.common.Result;
import com.alex.common.annotations.AvoidRepeatableCommit;
import com.alex.common.validator.group.Insert;
import com.alex.common.validator.group.Update;
import com.alex.finance.gift.person.service.GiftPersonInfoService;
import com.alex.finance.gift.personoption.service.GiftPersonRelationOptionService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
@Tag(name = "礼金往来人管理")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/gift-person-info-t")
public class GiftPersonInfoController {

    private final GiftPersonInfoService giftPersonInfoService;
    private final GiftPersonRelationOptionService giftPersonRelationOptionService;
    @Operation(summary = "礼金往来人分页查询")
    @PostMapping(value = "/page")
    public Result<Page<GiftPersonInfoVo>> getPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                                  @RequestParam(value = "pageSize", required = false) Long pageSize,
                                                  @RequestBody(required = false) GiftPersonQuery query) {
        return Result.success(giftPersonInfoService.getPage(pageNum, pageSize, query));
    }
    @Operation(summary = "礼金往来人列表查询")
    @PostMapping(value = "/list")
    public Result<List<GiftPersonInfoVo>> getList(@RequestBody(required = false) GiftPersonQuery query) {
        return Result.success(giftPersonInfoService.getList(query));
    }
    @Operation(summary = "礼金往来人概览统计")
    @GetMapping(value = "/summary")
    public Result<GiftPersonSummaryVo> summary() {
        return Result.success(giftPersonInfoService.getSummary());
    }
    @Operation(summary = "礼金往来人业务分页")
    @PostMapping(value = "/business-page")
    public Result<Page<GiftPersonBusinessVo>> businessPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                                           @RequestParam(value = "pageSize", required = false) Long pageSize,
                                                           @RequestBody(required = false) GiftPersonQuery query) {
        return Result.success(giftPersonInfoService.getBusinessPage(pageNum, pageSize, query));
    }
    @Operation(summary = "礼金往来人个人档案")
    @GetMapping(value = "/profile")
    public Result<GiftPersonProfileVo> profile(@RequestParam(value = "id") Long id) {
        return Result.success(giftPersonInfoService.getProfile(id));
    }
    @Operation(summary = "联系人关系下拉选项（含用户私有自定义）")
    @GetMapping(value = "/relation-options")
    public Result<GiftPersonRelationOptionsVo> relationOptions(
            @RequestParam(value = "personId", required = false) Long personId) {
        return Result.success(giftPersonRelationOptionService.listRelationOptions(personId));
    }
    @Operation(summary = "家庭组成员下拉（含 shadow person 懒加载）")
    @GetMapping(value = "/org-member-options")
    public Result<List<GiftPersonInfoVo>> orgMemberOptions(
            @RequestParam(value = "keyword", required = false) String keyword) {
        return Result.success(giftPersonInfoService.listOrgMemberOptions(keyword));
    }
    @Operation(summary = "礼金往来人详情")
    @GetMapping
    public Result<GiftPersonInfoVo> query(@RequestParam(value = "id") Long id) {
        return Result.success(giftPersonInfoService.queryGiftPersonInfo(id));
    }

    @AvoidRepeatableCommit
    @Operation(summary = "新增礼金往来人")
    @PostMapping
    public Result<GiftPersonInfoVo> add(@Validated({Insert.class}) @RequestBody GiftPersonInfoVo giftPersonInfoVo) {
        return Result.success(giftPersonInfoService.addGiftPersonInfo(giftPersonInfoVo));
    }
    @Operation(summary = "修改礼金往来人")
    @PutMapping
    public Result<Boolean> update(@Validated({Update.class}) @RequestBody GiftPersonInfoVo giftPersonInfoVo) {
        return Result.success(giftPersonInfoService.updateGiftPersonInfo(giftPersonInfoVo));
    }
    @Operation(summary = "删除礼金往来人")
    @DeleteMapping
    public Result<Boolean> delete(@RequestParam("ids") String ids) {
        return Result.success(giftPersonInfoService.deleteGiftPersonInfo(ids));
    }
}
