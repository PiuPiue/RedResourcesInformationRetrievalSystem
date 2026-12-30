package edu.hrbeu.redresources.controller;

import edu.hrbeu.redresources.common.api.Result;
import edu.hrbeu.redresources.common.util.IpUtil;
import edu.hrbeu.redresources.dto.admin.AiModelConfigRequest;
import edu.hrbeu.redresources.service.AdminAiConfigService;
import edu.hrbeu.redresources.vo.admin.AiModelConfigVO;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Tag(name = "后台-AI模型配置")
@RestController
@RequestMapping("/api/v1/admin/ai-configs")
@RequiredArgsConstructor
public class AdminAiConfigController {

    private final AdminAiConfigService adminAiConfigService;

    @Operation(summary = "查询 AI 模型配置列表（密钥脱敏）")
    @GetMapping
    public Result<List<AiModelConfigVO>> list() {
        return Result.ok(adminAiConfigService.list());
    }

    @Operation(summary = "新增 AI 模型配置")
    @PostMapping("/create")
    public Result<AiModelConfigVO> create(@Valid @RequestBody AiModelConfigRequest req, HttpServletRequest request) {
        return Result.ok(adminAiConfigService.create(req, IpUtil.getClientIp(request)));
    }

    @Operation(summary = "更新 AI 模型配置")
    @PostMapping("/{id}/update")
    public Result<AiModelConfigVO> update(@PathVariable Long id,
                                          @Valid @RequestBody AiModelConfigRequest req,
                                          HttpServletRequest request) {
        return Result.ok(adminAiConfigService.update(id, req, IpUtil.getClientIp(request)));
    }

    @Operation(summary = "启用指定 AI 模型配置")
    @PostMapping("/{id}/activate")
    public Result<Void> activate(@PathVariable Long id, HttpServletRequest request) {
        adminAiConfigService.activate(id, IpUtil.getClientIp(request));
        return Result.ok();
    }

    @Operation(summary = "测试 AI 模型连通性")
    @PostMapping("/{id}/test")
    public Result<Map<String, Object>> test(@PathVariable Long id) {
        return Result.ok(adminAiConfigService.testConnectivity(id));
    }

    @Operation(summary = "删除 AI 模型配置")
    @PostMapping("/{id}/delete")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        adminAiConfigService.delete(id, IpUtil.getClientIp(request));
        return Result.ok();
    }
}
