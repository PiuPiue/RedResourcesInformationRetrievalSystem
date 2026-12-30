package edu.hrbeu.redresources.service;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import edu.hrbeu.redresources.common.api.PageResult;
import edu.hrbeu.redresources.common.api.ResultCode;
import edu.hrbeu.redresources.common.enums.ActionType;
import edu.hrbeu.redresources.common.enums.FileType;
import edu.hrbeu.redresources.common.enums.ResourceStatus;
import edu.hrbeu.redresources.common.enums.ResourceType;
import edu.hrbeu.redresources.common.exception.BusinessException;
import edu.hrbeu.redresources.entity.ResourceEntity;
import edu.hrbeu.redresources.entity.ResourceFile;
import edu.hrbeu.redresources.mapper.ResourceFileMapper;
import edu.hrbeu.redresources.mapper.ResourceMapper;
import edu.hrbeu.redresources.mapper.SysLogMapper;
import edu.hrbeu.redresources.mapper.TagMapper;
import edu.hrbeu.redresources.vo.portal.PortalResourceDetailVO;
import edu.hrbeu.redresources.vo.portal.PortalResourceVO;
import edu.hrbeu.redresources.vo.portal.RelatedResourceVO;
import edu.hrbeu.redresources.vo.portal.ResourceFileVO;
import edu.hrbeu.redresources.vo.portal.TagSimpleVO;
import edu.hrbeu.redresources.vo.portal.TagVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PortalResourceService {

    private final ResourceMapper resourceMapper;
    private final ResourceFileMapper resourceFileMapper;
    private final TagMapper tagMapper;
    private final SysLogMapper sysLogMapper;
    private final MinioStorageService minioStorageService;
    private final AuditLogService auditLogService;

    public PageResult<PortalResourceVO> search(String keyword, String searchMode, String resourceType,
                                               String fileType, String tagIdsRaw, Integer yearStart,
                                               Integer yearEnd, String sort, long page, long size, String ip) {
        long safePage = Math.max(1, page);
        long safeSize = Math.min(100, Math.max(1, size));

        List<Long> tagIds = parseTagIds(tagIdsRaw);
        String trimmedKeyword = StringUtils.hasText(keyword) ? keyword.trim() : null;
        String normResourceType = StringUtils.hasText(resourceType) ? resourceType.trim().toUpperCase() : null;
        String normFileType = StringUtils.hasText(fileType) ? fileType.trim().toUpperCase() : null;
        String normSort = StringUtils.hasText(sort) ? sort.trim().toUpperCase() : "RELEVANCE";

        // 初版走 PG 关键词 + JSONB + 标签联合检索；后续 P2 在 searchMode=VECTOR/HYBRID 时接入 pgvector 混合排序
        IPage<ResourceEntity> pageData = resourceMapper.searchPortalResources(
                new Page<>(safePage, safeSize),
                trimmedKeyword, normResourceType, normFileType, tagIds, yearStart, yearEnd, normSort
        );

        if (StringUtils.hasText(trimmedKeyword)) {
            Long userId = StpUtil.isLogin() ? StpUtil.getLoginIdAsLong() : null;
            auditLogService.record(userId, ActionType.SEARCH, null, trimmedKeyword,
                    Map.of(
                            "searchMode", StringUtils.hasText(searchMode) ? searchMode : "KEYWORD",
                            "resourceType", normResourceType == null ? "" : normResourceType,
                            "total", pageData.getTotal()
                    ), ip);
        }

        List<PortalResourceVO> records = assemblePortalVOs(pageData.getRecords());
        return PageResult.from(pageData, records);
    }

    public PortalResourceDetailVO getDetail(Long id, String ip) {
        ResourceEntity entity = resourceMapper.selectById(id);
        if (entity == null || !Objects.equals(entity.getStatus(), ResourceStatus.PUBLISHED.getCode())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "资源不存在或未发布");
        }

        resourceMapper.incrementViewCount(id);
        entity.setViewCount((entity.getViewCount() == null ? 0L : entity.getViewCount()) + 1);

        Long userId = StpUtil.isLogin() ? StpUtil.getLoginIdAsLong() : null;
        auditLogService.record(userId, ActionType.VIEW, id, null,
                Map.of("resourceCode", entity.getResourceCode(), "name", entity.getName()), ip);

        Map<Long, List<TagSimpleVO>> tagMap = loadTagsMap(List.of(id));
        List<TagSimpleVO> tags = tagMap.getOrDefault(id, Collections.emptyList());

        List<ResourceFile> files = resourceFileMapper.selectList(
                new LambdaQueryWrapper<ResourceFile>()
                        .eq(ResourceFile::getResourceId, id)
                        .orderByAsc(ResourceFile::getSortOrder, ResourceFile::getId)
        );
        List<String> fileTypes = files.stream()
                .map(ResourceFile::getFileType)
                .filter(StringUtils::hasText)
                .distinct()
                .toList();

        List<Long> tagIds = tags.stream().map(TagSimpleVO::getId).toList();
        List<ResourceEntity> related = resourceMapper.selectRelatedResources(id, tagIds, entity.getResourceType(), 6);

        PortalResourceDetailVO vo = new PortalResourceDetailVO();
        copyPortalBase(entity, vo, tags, fileTypes);
        vo.setFiles(files.stream().map(ResourceFileVO::from).toList());
        vo.setRelatedResources(related.stream().map(r -> {
            RelatedResourceVO rv = new RelatedResourceVO();
            rv.setId(r.getId());
            rv.setName(r.getName());
            rv.setResourceType(r.getResourceType());
            rv.setCoverUrl(minioStorageService.resolveAccessUrl(r.getCoverUrl()));
            return rv;
        }).toList());
        return vo;
    }

    public List<PortalResourceVO> getRecommended(int limit) {
        int safeLimit = Math.min(50, Math.max(1, limit));
        List<ResourceEntity> list = resourceMapper.selectList(
                new LambdaQueryWrapper<ResourceEntity>()
                        .eq(ResourceEntity::getStatus, ResourceStatus.PUBLISHED.getCode())
                        .eq(ResourceEntity::getIsRecommended, true)
                        .orderByDesc(ResourceEntity::getUpdateTime, ResourceEntity::getViewCount)
                        .last("LIMIT " + safeLimit)
        );
        return assemblePortalVOs(list);
    }

    public List<Map<String, Object>> getRankings(String type, String range, int limit) {
        int safeLimit = Math.min(50, Math.max(1, limit));
        String normType = StringUtils.hasText(type) ? type.trim().toUpperCase() : "VIEW";
        String normRange = StringUtils.hasText(range) ? range.trim().toUpperCase() : "MONTH";

        LocalDateTime since = switch (normRange) {
            case "WEEK" -> LocalDateTime.now().minusDays(7);
            case "MONTH" -> LocalDateTime.now().minusDays(30);
            case "ALL" -> null;
            default -> LocalDateTime.now().minusDays(30);
        };

        if ("SEARCH".equals(normType)) {
            return sysLogMapper.selectHotSearchKeywords(since, safeLimit);
        }

        if ("ALL".equals(normRange)) {
            LambdaQueryWrapper<ResourceEntity> qw = new LambdaQueryWrapper<ResourceEntity>()
                    .eq(ResourceEntity::getStatus, ResourceStatus.PUBLISHED.getCode());
            if ("DOWNLOAD".equals(normType)) {
                qw.orderByDesc(ResourceEntity::getDownloadCount, ResourceEntity::getViewCount);
            } else {
                qw.orderByDesc(ResourceEntity::getViewCount, ResourceEntity::getCreateTime);
            }
            qw.last("LIMIT " + safeLimit);
            return resourceMapper.selectList(qw).stream().map(r -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("resourceId", r.getId());
                m.put("name", r.getName());
                m.put("resourceType", r.getResourceType());
                m.put("score", "DOWNLOAD".equals(normType) ? r.getDownloadCount() : r.getViewCount());
                return m;
            }).toList();
        }

        String actionType = "DOWNLOAD".equals(normType) ? ActionType.DOWNLOAD.getCode() : ActionType.VIEW.getCode();
        return sysLogMapper.selectResourceRanking(actionType, since, safeLimit);
    }

    public List<Map<String, Object>> getCategoryStats() {
        List<Map<String, Object>> raw = resourceMapper.countByCategory(true);
        Map<String, Long> countMap = new LinkedHashMap<>();
        for (Map<String, Object> row : raw) {
            String rt = String.valueOf(row.get("resourceType"));
            long cnt = ((Number) row.get("count")).longValue();
            countMap.put(rt, cnt);
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (ResourceType rt : ResourceType.values()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("resourceType", rt.getCode());
            item.put("label", rt.getLabel());
            item.put("count", countMap.getOrDefault(rt.getCode(), 0L));
            result.add(item);
        }
        return result;
    }

    public List<TagVO> getTags(String keyword, Integer limit) {
        String kw = StringUtils.hasText(keyword) ? keyword.trim() : null;
        List<Map<String, Object>> rows = tagMapper.selectTagsWithCount(kw, true, limit);
        return rows.stream().map(PortalResourceService::mapTagVO).toList();
    }

    public Map<String, Object> getMetaEnums() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("resourceTypes", Arrays.stream(ResourceType.values()).map(rt -> Map.of(
                "value", rt.getCode(),
                "label", rt.getLabel(),
                "codePrefix", rt.getCodePrefix()
        )).toList());
        result.put("fileTypes", Arrays.stream(FileType.values()).map(ft -> Map.of(
                "value", ft.getCode(),
                "label", ft.getLabel()
        )).toList());

        Map<String, List<Map<String, Object>>> extSchemas = new LinkedHashMap<>();
        List<Map<String, Object>> paperFields = List.of(
                field("journal", "发表期刊/报刊", false),
                field("author", "作者", false),
                field("affiliation", "作者单位", false),
                field("source", "信息来源", false),
                field("remark", "备注", false)
        );
        extSchemas.put("PAPER", paperFields);
        extSchemas.put("NEWSPAPER", paperFields);
        extSchemas.put("BOOK", List.of(
                field("publisher", "出版社", false),
                field("author", "作者", false),
                field("affiliation", "作者单位", false),
                field("isbn", "ISBN", false),
                field("remark", "备注", false)
        ));
        List<Map<String, Object>> videoFields = List.of(
                field("format", "形式", false),
                field("relevance", "相关度", false),
                field("episodes", "总集数", false),
                field("producer", "制作/出品方", false),
                field("broadcastChannel", "播出平台", false),
                field("remark", "备注", false)
        );
        extSchemas.put("VIDEO", videoFields);
        extSchemas.put("FILM", videoFields);
        extSchemas.put("RELIC", List.of(
                field("material", "质地", false),
                field("dimensions", "尺寸(cm)", false),
                field("level", "文物级别", false),
                field("condition", "完残程度", false)
        ));
        extSchemas.put("STORY", List.of(
                field("protagonist", "相关人物", false),
                field("remark", "备注", false)
        ));
        List<Map<String, Object>> generalFields = List.of(
                field("source", "来源/媒体名", false),
                field("author", "撰稿人/来源单位", false),
                field("location", "场馆地址", false),
                field("remark", "备注", false)
        );
        extSchemas.put("ARCHIVE", generalFields);
        extSchemas.put("VENUE", generalFields);
        extSchemas.put("MEDIA_REPORT", generalFields);

        result.put("extInfoSchemas", extSchemas);
        return result;
    }

    private Map<String, Object> field(String key, String label, boolean required) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("key", key);
        m.put("label", label);
        m.put("required", required);
        return m;
    }

    private List<PortalResourceVO> assemblePortalVOs(List<ResourceEntity> entities) {
        if (entities == null || entities.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> ids = entities.stream().map(ResourceEntity::getId).toList();
        Map<Long, List<TagSimpleVO>> tagMap = loadTagsMap(ids);
        Map<Long, List<String>> fileTypeMap = loadFileTypesMap(ids);

        return entities.stream().map(e -> {
            PortalResourceVO vo = new PortalResourceVO();
            copyPortalBase(e, vo,
                    tagMap.getOrDefault(e.getId(), Collections.emptyList()),
                    fileTypeMap.getOrDefault(e.getId(), Collections.emptyList()));
            return vo;
        }).toList();
    }

    private void copyPortalBase(ResourceEntity e, PortalResourceVO vo,
                                List<TagSimpleVO> tags, List<String> fileTypes) {
        vo.setId(e.getId());
        vo.setResourceCode(e.getResourceCode());
        vo.setName(e.getName());
        vo.setDescription(e.getDescription());
        vo.setResourceTime(e.getResourceTime());
        vo.setYearStart(e.getYearStart());
        vo.setYearEnd(e.getYearEnd());
        vo.setResourceType(e.getResourceType());
        vo.setFileTypes(fileTypes);
        vo.setCoverUrl(minioStorageService.resolveAccessUrl(e.getCoverUrl()));
        vo.setViewCount(e.getViewCount() == null ? 0L : e.getViewCount());
        vo.setDownloadCount(e.getDownloadCount() == null ? 0L : e.getDownloadCount());
        vo.setIsRecommended(Boolean.TRUE.equals(e.getIsRecommended()));
        vo.setTags(tags);
        vo.setExtInfo(e.getExtInfo() == null ? Collections.emptyMap() : e.getExtInfo());
        vo.setCreateTime(e.getCreateTime());
    }

    public Map<Long, List<TagSimpleVO>> loadTagsMap(List<Long> resourceIds) {
        if (resourceIds == null || resourceIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Map<String, Object>> rows = tagMapper.selectTagsByResourceIds(resourceIds);
        Map<Long, List<TagSimpleVO>> map = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            Long rid = ((Number) row.get("resourceId")).longValue();
            Long tid = ((Number) row.get("tagId")).longValue();
            String tname = String.valueOf(row.get("tagName"));
            map.computeIfAbsent(rid, k -> new ArrayList<>()).add(new TagSimpleVO(tid, tname));
        }
        return map;
    }

    public Map<Long, List<String>> loadFileTypesMap(List<Long> resourceIds) {
        if (resourceIds == null || resourceIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<ResourceFile> files = resourceFileMapper.selectList(
                new LambdaQueryWrapper<ResourceFile>()
                        .select(ResourceFile::getResourceId, ResourceFile::getFileType)
                        .in(ResourceFile::getResourceId, resourceIds)
        );
        Map<Long, Set<String>> setMap = new LinkedHashMap<>();
        for (ResourceFile f : files) {
            if (StringUtils.hasText(f.getFileType())) {
                setMap.computeIfAbsent(f.getResourceId(), k -> new LinkedHashSet<>()).add(f.getFileType());
            }
        }
        return setMap.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> new ArrayList<>(e.getValue())));
    }

    private List<Long> parseTagIds(String raw) {
        if (!StringUtils.hasText(raw)) {
            return Collections.emptyList();
        }
        List<Long> result = new ArrayList<>();
        for (String part : raw.split(",")) {
            String s = part.trim();
            if (!s.isEmpty()) {
                try {
                    result.add(Long.parseLong(s));
                } catch (NumberFormatException e) {
                    throw new BusinessException(ResultCode.BAD_REQUEST, "非法的标签 ID: " + s);
                }
            }
        }
        return result;
    }

    public static TagVO mapTagVO(Map<String, Object> row) {
        TagVO vo = new TagVO();
        vo.setId(((Number) row.get("id")).longValue());
        vo.setName((String) row.get("name"));
        vo.setDescription((String) row.get("description"));
        vo.setResourceCount(((Number) row.get("resourceCount")).longValue());
        Object ct = row.get("createTime");
        if (ct instanceof LocalDateTime ldt) {
            vo.setCreateTime(ldt);
        } else if (ct instanceof Timestamp ts) {
            vo.setCreateTime(ts.toLocalDateTime());
        }
        return vo;
    }
}
