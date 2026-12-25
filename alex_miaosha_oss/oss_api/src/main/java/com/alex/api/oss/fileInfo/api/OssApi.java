package com.alex.api.oss.fileInfo.api;

import com.alex.api.oss.fileInfo.fallback.OssFallbackFactory;
import com.alex.api.oss.fileInfo.vo.FileInfoVo;
import com.alex.base.common.Result;
import com.alex.common.config.FeignConfig;
import com.alex.common.exception.FileException;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * description:  文件管理控制器 api
 * author:       majf
 * createDate:   2023/1/13 13:58
 * version:      1.0.0
 */
@Component
@FeignClient(contextId = "ossApi", name = "alex-oss-${spring.profiles.active:dev}", path = "${api.version:/api/v1}/file-info", fallbackFactory = OssFallbackFactory.class, configuration = FeignConfig.class)
public interface OssApi {
    @Operation(summary = "获取文件信息表分页", description = "获取文件信息表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "fileInfoVo")}
    )
    Result<Page<FileInfoVo>> getPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
                                     @RequestParam(value = "pageSize", required = false) Long pageSize,
                                     @RequestBody(required = false) FileInfoVo fileInfoVo);
    @Operation(summary = "获取文件信息表详情", description = "获取文件信息表详情")
    @GetMapping
    Result<FileInfoVo> query(@RequestParam(value = "id") Long id);
    @Operation(summary = "新增文件信息表", description = "新增文件信息表")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    Result<FileInfoVo> add(@RequestParam(value = "type", required = false) String type,
                           @RequestPart(value = "file") MultipartFile file) throws FileException;
    @Operation(summary = "批量新增文件信息", description = "批量新增文件信息")
    @PostMapping(value = "/batch", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    Result<List<FileInfoVo>> addBatch(@RequestParam(value = "type", required = false) String type,
                                      @RequestPart(value = "file") List<MultipartFile> files) throws FileException;
    @Operation(summary = "多附件上传(并行/校验/Saga补偿)", description = "多附件并行上传，支持扩展名白名单校验、配额限制及失败补偿")
    @PostMapping(value = "/multi-upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    Result<List<FileInfoVo>> multiUpload(@RequestParam(value = "type", required = false) String type,
                                         @RequestPart(value = "file") List<MultipartFile> files) throws FileException;
    @Operation(summary = "修改文件信息表", description = "修改文件信息表")
    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    Result<FileInfoVo> update(@RequestParam(value = "id") Long id,
                              @RequestParam(value = "type", required = false) String type,
                              @RequestPart(value = "file") MultipartFile file) throws FileException;
    @Operation(summary = "刪除文件信息表", description = "刪除文件信息表")
    @DeleteMapping
    Result<Boolean> delete(@RequestParam("ids") String ids);
    @Operation(summary = "文件下载", description = "文件下载")
    @GetMapping("/fileDownload")
    @Parameters({
            @Parameter(description = "id", name = "id", required = true)}
    )
    void fileDownload(@RequestParam(value = "id") Long id);
    @Operation(summary = "获取文件信息列表", description = "获取文件信息列表")
    @GetMapping(value = "/getFileInfo")
    @Parameters({
            @Parameter(description = "文件id列表", name = "fileIdList", required = true),
            @Parameter(description = "是否公开预览直链 (true-免签直链, false-带时效签名直链, null-遵循存储桶预置策略)", name = "isPublic")}
    )
    Result<List<FileInfoVo>> getFileInfo(@RequestParam("fileIdList") List<Long> fileIdList,
                                         @RequestParam(value = "isPublic", required = false) Boolean isPublic);

    default Result<List<FileInfoVo>> getFileInfo(List<Long> fileIdList) {
        return getFileInfo(fileIdList, null);
    }
    @Operation(summary = "新增缩略图文件信息表", description = "新增缩略图文件信息表")
    @PostMapping(value = "addThumbnail", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    Result<FileInfoVo> addThumbnail(@RequestParam(value = "type", required = false) String type,
                                    @RequestPart(value = "file") MultipartFile file) throws FileException;
}
