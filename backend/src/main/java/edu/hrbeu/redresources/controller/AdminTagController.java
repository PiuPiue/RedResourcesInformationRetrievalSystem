package edu.hrbeu.redresources.controller;

import edu.hrbeu.redresources.common.api.PageResult;
import edu.hrbeu.redresources.common.api.Result;
import edu.hrbeu.redresources.common.util.IpUtil;
import edu.hrbeu.redresources.dto.admin.TagRequest;
import edu.hrbeu.redresources.service.AdminTagService;
import edu.hrbeu.redresources.vo.portal.TagVO;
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

@Tag(name = "后台-标签管理")
@RestController
@RequestMapping("/api/v1/admin/tags")
@RequiredArgsConstructor
public class AdminTagController {

    private final AdminTagService adminTagService;

    @Operation(summary = "分页/模糊查询标签列表")
    @GetMapping
    public Result<PageResult<TagVO>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "50") long size) {
        return Result.ok(adminTagService.list(keyword, page, size));
    }

    @Operation(summary = "新增标签")
    @PostMapping("/create")
    public Result<TagVO> create(@Valid @RequestBody TagRequest req, HttpServletRequest request) {
        return Result.ok(adminTagService.create(req, IpUtil.getClientIp(request)));
    }

    @Operation(summary = "修改标签")
    @PostMapping("/{id}/update")
    public Result<TagVO> update(@PathVariable Long id, @Valid @RequestBody TagRequest req, HttpServletRequest request) {
        return Result.ok(adminTagService.update(id, req, IpUtil.getClientIp(request)));
    }

    @Operation(summary = "删除标签")
    @PostMapping("/{id}/delete")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        adminTagService.delete(id, IpUtil.getClientIp(request));
        return Result.ok();
    }
}
