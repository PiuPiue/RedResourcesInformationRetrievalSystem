package edu.hrbeu.redresources.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import edu.hrbeu.redresources.common.enums.ResourceStatus;
import edu.hrbeu.redresources.common.enums.ResourceType;
import edu.hrbeu.redresources.common.enums.VectorStatus;
import edu.hrbeu.redresources.entity.ResourceEntity;
import edu.hrbeu.redresources.mapper.ResourceMapper;
import edu.hrbeu.redresources.mapper.SysLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminDashboardService {

    private final ResourceMapper resourceMapper;
    private final SysLogMapper sysLogMapper;

    public Map<String, Object> getStats() {
        long total = resourceMapper.selectCount(new LambdaQueryWrapper<>());
        long published = resourceMapper.selectCount(
                new LambdaQueryWrapper<ResourceEntity>().eq(ResourceEntity::getStatus, ResourceStatus.PUBLISHED.getCode())
        );
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        long monthNew = resourceMapper.selectCount(
                new LambdaQueryWrapper<ResourceEntity>().ge(ResourceEntity::getCreateTime, monthStart)
        );
        long vectorized = resourceMapper.selectCount(
                new LambdaQueryWrapper<ResourceEntity>().eq(ResourceEntity::getVectorStatus, VectorStatus.COMPLETED.getCode())
        );
        double vectorizedRatio = total == 0 ? 0.0 : Math.round((vectorized * 10000.0) / total) / 100.0;

        List<Map<String, Object>> rawDist = resourceMapper.countByCategory(false);
        Map<String, Long> distMap = new LinkedHashMap<>();
        for (Map<String, Object> row : rawDist) {
            distMap.put(String.valueOf(row.get("resourceType")), ((Number) row.get("count")).longValue());
        }
        List<Map<String, Object>> distribution = new ArrayList<>();
        for (ResourceType rt : ResourceType.values()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("resourceType", rt.getCode());
            item.put("label", rt.getLabel());
            item.put("count", distMap.getOrDefault(rt.getCode(), 0L));
            distribution.add(item);
        }

        List<Map<String, Object>> trend = sysLogMapper.selectDailyTrend(LocalDate.now().minusDays(6).atStartOfDay());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalResources", total);
        result.put("publishedResources", published);
        result.put("monthNewCount", monthNew);
        result.put("vectorizedCount", vectorized);
        result.put("vectorizedRatio", vectorizedRatio);
        result.put("categoryDistribution", distribution);
        result.put("recentTrend", trend);
        return result;
    }
}
