package edu.hrbeu.redresources.controller;

import edu.hrbeu.redresources.common.api.PageResult;
import edu.hrbeu.redresources.common.api.Result;
import edu.hrbeu.redresources.common.util.IpUtil;
import edu.hrbeu.redresources.service.PortalResourceService;
import edu.hrbeu.redresources.vo.portal.PortalResourceDetailVO;
import edu.hrbeu.redresources.vo.portal.PortalResourceVO;
import edu.hrbeu.redresources.vo.portal.TagVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Tag(name = "前台检索与门户")
@RestController
@RequestMapping("/api/v1/portal")
@RequiredArgsConstructor
public class PortalController {

    private final PortalResourceService portalResourceService;

    @Operation(summary = "统一资源检索")
    @GetMapping("/resources")
    public Result<PageResult<PortalResourceVO>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "KEYWORD") String searchMode,
            @RequestParam(required = false) String resourceType,
            @RequestParam(required = false) String fileType,
            @RequestParam(required = false) String tagIds,
            @RequestParam(required = false) Integer yearStart,
            @RequestParam(required = false) Integer yearEnd,
            @RequestParam(required = false, defaultValue = "RELEVANCE") String sort,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "20") long size,
            HttpServletRequest request) {
        return Result.ok(portalResourceService.search(
                keyword, searchMode, resourceType, fileType, tagIds,
                yearStart, yearEnd, sort, page, size, IpUtil.getClientIp(request)
        ));
    }

    @Operation(summary = "获取资源详情")
    @GetMapping("/resources/{id}")
    public Result<PortalResourceDetailVO> detail(@PathVariable Long id, HttpServletRequest request) {
        return Result.ok(portalResourceService.getDetail(id, IpUtil.getClientIp(request)));
    }

    @Operation(summary = "前台推荐资源列表")
    @GetMapping("/resources/recommended")
    public Result<List<PortalResourceVO>> recommended(@RequestParam(defaultValue = "8") int limit) {
        return Result.ok(portalResourceService.getRecommended(limit));
    }

    @Operation(summary = "热门排行榜（搜索榜/下载榜/浏览榜）")
    @GetMapping("/rankings")
    public Result<List<Map<String, Object>>> rankings(
            @RequestParam(defaultValue = "VIEW") String type,
            @RequestParam(defaultValue = "MONTH") String range,
            @RequestParam(defaultValue = "10") int limit) {
        return Result.ok(portalResourceService.getRankings(type, range, limit));
    }

    @Operation(summary = "分类计数统计")
    @GetMapping("/stats/categories")
    public Result<List<Map<String, Object>>> categoryStats() {
        return Result.ok(portalResourceService.getCategoryStats());
    }

    @Operation(summary = "前台标签列表")
    @GetMapping("/tags")
    public Result<List<TagVO>> tags(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer limit) {
        return Result.ok(portalResourceService.getTags(keyword, limit));
    }

    @Operation(summary = "元数据与枚举字典")
    @GetMapping("/meta/enums")
    public Result<Map<String, Object>> metaEnums() {
        return Result.ok(portalResourceService.getMetaEnums());
    }
}
