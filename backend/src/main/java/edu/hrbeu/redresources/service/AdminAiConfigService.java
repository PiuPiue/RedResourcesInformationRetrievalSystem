package edu.hrbeu.redresources.service;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import edu.hrbeu.redresources.common.api.ResultCode;
import edu.hrbeu.redresources.common.enums.ActionType;
import edu.hrbeu.redresources.common.enums.AiModelType;
import edu.hrbeu.redresources.common.exception.BusinessException;
import edu.hrbeu.redresources.common.util.CryptoUtil;
import edu.hrbeu.redresources.dto.admin.AiModelConfigRequest;
import edu.hrbeu.redresources.entity.AiModelConfig;
import edu.hrbeu.redresources.mapper.AiModelConfigMapper;
import edu.hrbeu.redresources.vo.admin.AiModelConfigVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminAiConfigService {

    private final AiModelConfigMapper aiModelConfigMapper;
    private final AuditLogService auditLogService;

    @Value("${app.crypto.secret}")
    private String cryptoSecret;

    public List<AiModelConfigVO> list() {
        List<AiModelConfig> configs = aiModelConfigMapper.selectList(
                new LambdaQueryWrapper<AiModelConfig>()
                        .orderByAsc(AiModelConfig::getModelType)
                        .orderByDesc(AiModelConfig::getIsActive, AiModelConfig::getUpdateTime)
        );
        return configs.stream().map(this::toVO).toList();
    }

    @Transactional(rollbackFor = Exception.class)
    public AiModelConfigVO create(AiModelConfigRequest req, String ip) {
        String modelType = validateModelType(req.getModelType());
        AiModelConfig config = new AiModelConfig();
        config.setName(req.getName().trim());
        config.setProvider(req.getProvider().trim().toUpperCase());
        config.setModelType(modelType);
        config.setModelName(req.getModelName().trim());
        config.setBaseUrl(req.getBaseUrl().trim());
        config.setApiKey(StringUtils.hasText(req.getApiKey())
                ? CryptoUtil.encrypt(req.getApiKey().trim(), cryptoSecret) : null);
        config.setDimension(req.getDimension());
        config.setIsActive(false);
        config.setRemark(req.getRemark());
        aiModelConfigMapper.insert(config);

        auditLogService.record(StpUtil.getLoginIdAsLong(), ActionType.CREATE, null, null,
                Map.of("target", "AI_CONFIG", "configId", config.getId(), "modelName", config.getModelName()), ip);
        return toVO(config);
    }

    @Transactional(rollbackFor = Exception.class)
    public AiModelConfigVO update(Long id, AiModelConfigRequest req, String ip) {
        AiModelConfig config = requireConfig(id);
        String modelType = validateModelType(req.getModelType());
        if (!config.getModelType().equals(modelType) && Boolean.TRUE.equals(config.getIsActive())) {
            config.setIsActive(false);
        }
        config.setName(req.getName().trim());
        config.setProvider(req.getProvider().trim().toUpperCase());
        config.setModelType(modelType);
        config.setModelName(req.getModelName().trim());
        config.setBaseUrl(req.getBaseUrl().trim());
        if (StringUtils.hasText(req.getApiKey())) {
            config.setApiKey(CryptoUtil.encrypt(req.getApiKey().trim(), cryptoSecret));
        }
        config.setDimension(req.getDimension());
        config.setRemark(req.getRemark());
        aiModelConfigMapper.updateById(config);

        auditLogService.record(StpUtil.getLoginIdAsLong(), ActionType.UPDATE, null, null,
                Map.of("target", "AI_CONFIG", "configId", id, "modelName", config.getModelName()), ip);
        return toVO(config);
    }

    @Transactional(rollbackFor = Exception.class)
    public void activate(Long id, String ip) {
        AiModelConfig config = requireConfig(id);
        // 先将同类型其余配置置为未启用，避免触发部分唯一索引冲突
        aiModelConfigMapper.update(null, new LambdaUpdateWrapper<AiModelConfig>()
                .eq(AiModelConfig::getModelType, config.getModelType())
                .eq(AiModelConfig::getIsActive, true)
                .set(AiModelConfig::getIsActive, false));
        config.setIsActive(true);
        aiModelConfigMapper.updateById(config);

        auditLogService.record(StpUtil.getLoginIdAsLong(), ActionType.UPDATE, null, null,
                Map.of("target", "AI_CONFIG_ACTIVATE", "configId", id, "modelType", config.getModelType()), ip);
    }

    public Map<String, Object> testConnectivity(Long id) {
        AiModelConfig config = requireConfig(id);
        String baseUrl = config.getBaseUrl().replaceAll("/+$", "");
        String probeUrl = baseUrl.endsWith("/models") ? baseUrl : baseUrl + "/models";
        String plainKey = StringUtils.hasText(config.getApiKey())
                ? CryptoUtil.decrypt(config.getApiKey(), cryptoSecret) : null;

        long start = System.currentTimeMillis();
        Map<String, Object> result = new LinkedHashMap<>();
        try {
            HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
            HttpRequest.Builder rb = HttpRequest.newBuilder()
                    .uri(URI.create(probeUrl))
                    .timeout(Duration.ofSeconds(10))
                    .GET();
            if (StringUtils.hasText(plainKey)) {
                rb.header("Authorization", "Bearer " + plainKey);
            }
            HttpResponse<String> resp = client.send(rb.build(), HttpResponse.BodyHandlers.ofString());
            long elapsed = System.currentTimeMillis() - start;
            boolean ok = resp.statusCode() >= 200 && resp.statusCode() < 300;
            result.put("available", ok);
            result.put("httpStatus", resp.statusCode());
            result.put("latencyMs", elapsed);
            result.put("message", ok ? "模型接口连通正常" : "探活返回非 2xx 状态码: " + resp.statusCode());
        } catch (Exception e) {
            result.put("available", false);
            result.put("latencyMs", System.currentTimeMillis() - start);
            result.put("message", "连通性测试失败: " + e.getMessage());
        }
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, String ip) {
        AiModelConfig config = requireConfig(id);
        aiModelConfigMapper.deleteById(id);
        auditLogService.record(StpUtil.getLoginIdAsLong(), ActionType.DELETE, null, null,
                Map.of("target", "AI_CONFIG", "configId", id, "name", config.getName()), ip);
    }

    private AiModelConfig requireConfig(Long id) {
        AiModelConfig config = aiModelConfigMapper.selectById(id);
        if (config == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "AI 模型配置不存在");
        }
        return config;
    }

    private String validateModelType(String raw) {
        String upper = raw.trim().toUpperCase();
        if (!AiModelType.EMBEDDING.getCode().equals(upper) && !AiModelType.CHAT.getCode().equals(upper)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "模型类型仅支持 EMBEDDING 或 CHAT");
        }
        return upper;
    }

    private AiModelConfigVO toVO(AiModelConfig c) {
        AiModelConfigVO vo = new AiModelConfigVO();
        vo.setId(c.getId());
        vo.setName(c.getName());
        vo.setProvider(c.getProvider());
        vo.setModelType(c.getModelType());
        vo.setModelName(c.getModelName());
        vo.setBaseUrl(c.getBaseUrl());
        if (StringUtils.hasText(c.getApiKey())) {
            try {
                vo.setApiKeyMasked(CryptoUtil.maskSecret(CryptoUtil.decrypt(c.getApiKey(), cryptoSecret)));
            } catch (Exception e) {
                vo.setApiKeyMasked("****");
            }
        } else {
            vo.setApiKeyMasked("");
        }
        vo.setDimension(c.getDimension());
        vo.setIsActive(Boolean.TRUE.equals(c.getIsActive()));
        vo.setRemark(c.getRemark());
        vo.setCreateTime(c.getCreateTime());
        vo.setUpdateTime(c.getUpdateTime());
        return vo;
    }
}
