package edu.hrbeu.redresources.controller;

import edu.hrbeu.redresources.common.api.Result;
import edu.hrbeu.redresources.service.AdminDashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "后台-仪表盘概览")
@RestController
@RequestMapping("/api/v1/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;

    @Operation(summary = "仪表盘统计概览")
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        return Result.ok(adminDashboardService.getStats());
    }
}
