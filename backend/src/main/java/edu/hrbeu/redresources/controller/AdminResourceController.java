package edu.hrbeu.redresources.controller;

import edu.hrbeu.redresources.common.api.PageResult;
import edu.hrbeu.redresources.common.api.Result;
import edu.hrbeu.redresources.common.util.IpUtil;
import edu.hrbeu.redresources.dto.admin.BatchIdsRequest;
import edu.hrbeu.redresources.dto.admin.BatchStatusRequest;
import edu.hrbeu.redresources.dto.admin.RecommendUpdateRequest;
import edu.hrbeu.redresources.dto.admin.ResourceCreateRequest;
import edu.hrbeu.redresources.dto.admin.ResourceFileRequest;
import edu.hrbeu.redresources.dto.admin.ResourceUpdateRequest;
import edu.hrbeu.redresources.dto.admin.StatusUpdateRequest;
import edu.hrbeu.redresources.service.AdminResourceService;
import edu.hrbeu.redresources.vo.admin.AdminResourceVO;
import edu.hrbeu.redresources.vo.portal.ResourceFileVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "后台-资源与附件管理")
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminResourceController {

    private final AdminResourceService adminResourceService;

    @Operation(summary = "后台资源分页列表")
    @GetMapping("/resources")
    public Result<PageResult<AdminResourceVO>> page(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String resourceType,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Boolean isRecommended,
            @RequestParam(required = false) Long tagId,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "20") long size) {
        return Result.ok(adminResourceService.page(keyword, resourceType, status, isRecommended, tagId, page, size));
    }

    @Operation(summary = "后台查看资源完整详情（不增加浏览量）")
    @GetMapping("/resources/{id}")
    public Result<AdminResourceVO> detail(@PathVariable Long id) {
        return Result.ok(adminResourceService.detail(id));
    }

    @Operation(summary = "新增资源")
    @PostMapping("/resources/create")
    public Result<AdminResourceVO> create(@Valid @RequestBody ResourceCreateRequest req, HttpServletRequest request) {
        return Result.ok(adminResourceService.create(req, IpUtil.getClientIp(request)));
    }

    @Operation(summary = "更新资源")
    @PostMapping("/resources/{id}/update")
    public Result<AdminResourceVO> update(@PathVariable Long id,
                                          @Valid @RequestBody ResourceUpdateRequest req,
                                          HttpServletRequest request) {
        return Result.ok(adminResourceService.update(id, req, IpUtil.getClientIp(request)));
    }

    @Operation(summary = "修改资源上下架状态")
    @PostMapping("/resources/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id,
                                     @Valid @RequestBody StatusUpdateRequest req,
                                     HttpServletRequest request) {
        adminResourceService.updateStatus(id, req.getStatus(), IpUtil.getClientIp(request));
        return Result.ok();
    }

    @Operation(summary = "批量修改资源上下架状态")
    @PostMapping("/resources/batch-status")
    public Result<Void> batchStatus(@Valid @RequestBody BatchStatusRequest req, HttpServletRequest request) {
        adminResourceService.batchUpdateStatus(req.getIds(), req.getStatus(), IpUtil.getClientIp(request));
        return Result.ok();
    }

    @Operation(summary = "设置/取消前台推荐")
    @PostMapping("/resources/{id}/recommend")
    public Result<Void> recommend(@PathVariable Long id,
                                  @Valid @RequestBody RecommendUpdateRequest req,
                                  HttpServletRequest request) {
        adminResourceService.updateRecommend(id, req.getIsRecommended(), IpUtil.getClientIp(request));
        return Result.ok();
    }

    @Operation(summary = "逻辑删除资源")
    @PostMapping("/resources/{id}/delete")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        adminResourceService.delete(id, IpUtil.getClientIp(request));
        return Result.ok();
    }

    @Operation(summary = "批量逻辑删除资源")
    @PostMapping("/resources/batch-delete")
    public Result<Void> batchDelete(@Valid @RequestBody BatchIdsRequest req, HttpServletRequest request) {
        adminResourceService.batchDelete(req.getIds(), IpUtil.getClientIp(request));
        return Result.ok();
    }

    @Operation(summary = "给指定资源追加附件或外链")
    @PostMapping("/resources/{resourceId}/files/create")
    public Result<ResourceFileVO> addFile(@PathVariable Long resourceId,
                                          @Valid @RequestBody ResourceFileRequest req,
                                          HttpServletRequest request) {
        return Result.ok(adminResourceService.addFile(resourceId, req, IpUtil.getClientIp(request)));
    }

    @Operation(summary = "修改资源附件或外链")
    @PostMapping("/files/{fileId}/update")
    public Result<ResourceFileVO> updateFile(@PathVariable Long fileId,
                                             @Valid @RequestBody ResourceFileRequest req,
                                             HttpServletRequest request) {
        return Result.ok(adminResourceService.updateFile(fileId, req, IpUtil.getClientIp(request)));
    }

    @Operation(summary = "删除单个附件")
    @PostMapping("/files/{fileId}/delete")
    public Result<Void> deleteFile(@PathVariable Long fileId, HttpServletRequest request) {
        adminResourceService.deleteFile(fileId, IpUtil.getClientIp(request));
        return Result.ok();
    }
}
