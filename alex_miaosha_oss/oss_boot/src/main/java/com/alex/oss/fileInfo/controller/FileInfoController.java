package com.alex.oss.fileInfo.controller;

import com.alex.api.oss.fileInfo.vo.FileInfoVo;
import com.alex.base.common.Result;
import com.alex.common.annotations.LogRestRequest;
import com.alex.oss.fileInfo.service.FileInfoService;
import com.alex.common.annotations.AvoidRepeatableCommit;
import com.alex.common.exception.FileException;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.minio.errors.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.List;

/**
 * description: 文件信息表restApi
 * author: alex
 * createDate: 2023-01-30 14:08:29
 * version: 1.0.0
 */
@Tag(name = "文件信息表相关接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("${api.version:/api/v1}/file-info")
public class FileInfoController {

    private final FileInfoService fileInfoService;

    @LogRestRequest(apiName = "获取文件信息表分页")
    @Operation(summary = "获取文件信息表分页", description = "获取文件信息表分页")
    @PostMapping(value = "/page")
    @Parameters({
            @Parameter(description = "页码", name = "pageNum"),
            @Parameter(description = "每页大小", name = "pageSize"),
            @Parameter(description = "查询条件", name = "fileInfoVo") })
    public Result<Page<FileInfoVo>> getPage(@RequestParam(value = "pageNum", required = false) Long pageNum,
            @RequestParam(value = "pageSize", required = false) Long pageSize,
            @RequestBody(required = false) FileInfoVo fileInfoVo) {
        return Result.success(fileInfoService.getPage(pageNum, pageSize, fileInfoVo));
    }

    @LogRestRequest(apiName = "获取文件信息表详情")
    @Operation(summary = "获取文件信息表详情", description = "获取文件信息表详情")
    @GetMapping
    public Result<FileInfoVo> query(@RequestParam(value = "id") Long id) throws ServerException,
            InsufficientDataException, ErrorResponseException, IOException, NoSuchAlgorithmException,
            InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
        return Result.success(fileInfoService.queryFileInfo(id));
    }

    @LogRestRequest(apiName = "新增文件信息表")
    @AvoidRepeatableCommit
    @Operation(summary = "新增文件信息表", description = "新增文件信息表")
    @PostMapping
    public Result<FileInfoVo> add(@RequestParam(value = "type", required = false) String type,
            @RequestPart(value = "file") MultipartFile file,
            @RequestParam(value = "isThumbnail", required = false, defaultValue = "true") boolean isThumbnail,
            @RequestParam(value = "isNormal", required = false, defaultValue = "true") boolean isNormal)
            throws FileException {
        return Result.success(fileInfoService.addFileInfo(type, file, isThumbnail, isNormal));
    }

    @LogRestRequest(apiName = "批量新增文件信息")
    @AvoidRepeatableCommit
    @Operation(summary = "批量新增文件信息", description = "批量新增文件信息")
    @PostMapping(value = "/batch")
    public Result<List<FileInfoVo>> addBatch(@RequestParam(value = "type", required = false) String type,
            @RequestPart(value = "file") List<MultipartFile> files,
            @RequestParam(value = "isThumbnail", required = false, defaultValue = "true") boolean isThumbnail,
            @RequestParam(value = "isNormal", required = false, defaultValue = "true") boolean isNormal)
            throws FileException {
        return Result.success(fileInfoService.addBatchFileInfo(type, files, isThumbnail, isNormal));
    }

    @LogRestRequest(apiName = "多附件上传")
    @AvoidRepeatableCommit
    @Operation(summary = "多附件上传(并行/校验/Saga补偿)", description = "多附件并行上传，支持扩展名白名单校验、配额限制及失败补偿")
    @PostMapping(value = "/multi-upload")
    public Result<List<FileInfoVo>> multiUpload(@RequestParam(value = "type", required = false) String type,
            @RequestPart(value = "file", required = false) List<MultipartFile> file,
            @RequestPart(value = "files", required = false) List<MultipartFile> files,
            @RequestParam(value = "isThumbnail", required = false, defaultValue = "true") boolean isThumbnail,
            @RequestParam(value = "isNormal", required = false, defaultValue = "true") boolean isNormal)
            throws FileException {
        List<MultipartFile> uploadList = (files != null && !files.isEmpty()) ? files : file;
        return Result.success(fileInfoService.uploadMultipleFiles(type, uploadList, isThumbnail, isNormal));
    }

    @LogRestRequest(apiName = "修改文件信息表")
    @Operation(summary = "修改文件信息表", description = "修改文件信息表")
    @PutMapping
    public Result<FileInfoVo> update(@RequestParam(value = "id") Long id,
            @RequestParam(value = "type", required = false) String type,
            @RequestPart(value = "file") MultipartFile file,
            @RequestParam(value = "isThumbnail", required = false, defaultValue = "true") boolean isThumbnail,
            @RequestParam(value = "isNormal", required = false, defaultValue = "true") boolean isNormal)
            throws FileException {
        return Result.success(fileInfoService.updateFileInfo(id, type, file, isThumbnail, isNormal));
    }

    @LogRestRequest(apiName = "刪除文件信息表")
    @Operation(summary = "刪除文件信息表", description = "刪除文件信息表")
    @DeleteMapping
    public Result<Boolean> delete(@RequestParam("ids") String ids) {
        return Result.success(fileInfoService.deleteFileInfo(ids));
    }

    @LogRestRequest(apiName = "文件下载")
    @Operation(summary = "文件下载", description = "流式下载文件至客户端")
    @GetMapping("/fileDownload")
    @Parameters({
            @Parameter(description = "id", name = "id", required = true) })
    public void fileDownload(@RequestParam(value = "id") Long id, jakarta.servlet.http.HttpServletResponse response) {
        fileInfoService.fileDownload(id, response);
    }

    @LogRestRequest(apiName = "获取文件信息")
    @Operation(summary = "获取文件信息", description = "获取文件信息")
    @GetMapping("/getFileInfo")
    @Parameters({
            @Parameter(description = "文件id列表", name = "fileIdList", required = true),
            @Parameter(description = "是否公开预览直链 (true-免签直链, false-带时效签名直链, null-遵循存储桶预置策略)", name = "isPublic") })
    public Result<List<FileInfoVo>> getFileInfo(
            @RequestParam(value = "fileIdList") List<Long> fileIdList,
            @RequestParam(value = "isPublic", required = false) Boolean isPublic) {
        return Result.success(fileInfoService.getFileInfo(fileIdList, isPublic));
    }
}
