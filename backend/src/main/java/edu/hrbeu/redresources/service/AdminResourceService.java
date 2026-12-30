package edu.hrbeu.redresources.service;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import edu.hrbeu.redresources.common.api.PageResult;
import edu.hrbeu.redresources.common.api.ResultCode;
import edu.hrbeu.redresources.common.enums.ActionType;
import edu.hrbeu.redresources.common.enums.FileType;
import edu.hrbeu.redresources.common.enums.LinkType;
import edu.hrbeu.redresources.common.enums.PreviewStatus;
import edu.hrbeu.redresources.common.enums.ResourceStatus;
import edu.hrbeu.redresources.common.enums.ResourceType;
import edu.hrbeu.redresources.common.enums.VectorStatus;
import edu.hrbeu.redresources.common.exception.BusinessException;
import edu.hrbeu.redresources.dto.admin.ResourceCreateRequest;
import edu.hrbeu.redresources.dto.admin.ResourceFileRequest;
import edu.hrbeu.redresources.dto.admin.ResourceUpdateRequest;
import edu.hrbeu.redresources.entity.ResourceContent;
import edu.hrbeu.redresources.entity.ResourceEntity;
import edu.hrbeu.redresources.entity.ResourceFile;
import edu.hrbeu.redresources.entity.ResourceTag;
import edu.hrbeu.redresources.mapper.ResourceContentMapper;
import edu.hrbeu.redresources.mapper.ResourceFileMapper;
import edu.hrbeu.redresources.mapper.ResourceMapper;
import edu.hrbeu.redresources.mapper.ResourceTagMapper;
import edu.hrbeu.redresources.vo.admin.AdminResourceVO;
import edu.hrbeu.redresources.vo.portal.ResourceFileVO;
import edu.hrbeu.redresources.vo.portal.TagSimpleVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class AdminResourceService {

    private final ResourceMapper resourceMapper;
    private final ResourceFileMapper resourceFileMapper;
    private final ResourceTagMapper resourceTagMapper;
    private final ResourceContentMapper resourceContentMapper;
    private final PortalResourceService portalResourceService;
    private final MinioStorageService minioStorageService;
    private final AuditLogService auditLogService;

    public PageResult<AdminResourceVO> page(String keyword, String resourceType, Integer status,
                                            Boolean isRecommended, Long tagId, long page, long size) {
        long safePage = Math.max(1, page);
        long safeSize = Math.min(100, Math.max(1, size));

        String kw = StringUtils.hasText(keyword) ? keyword.trim() : null;
        String rt = StringUtils.hasText(resourceType) ? resourceType.trim().toUpperCase() : null;

        IPage<ResourceEntity> pageData = resourceMapper.searchAdminResources(
                new Page<>(safePage, safeSize), kw, rt, status, isRecommended, tagId
        );

        List<ResourceEntity> entities = pageData.getRecords();
        if (entities.isEmpty()) {
            return PageResult.from(pageData, Collections.emptyList());
        }

        List<Long> ids = entities.stream().map(ResourceEntity::getId).toList();
        Map<Long, List<TagSimpleVO>> tagMap = portalResourceService.loadTagsMap(ids);
        Map<Long, List<String>> fileTypeMap = portalResourceService.loadFileTypesMap(ids);

        List<AdminResourceVO> records = entities.stream()
                .map(e -> toAdminVO(e,
                        tagMap.getOrDefault(e.getId(), Collections.emptyList()),
                        fileTypeMap.getOrDefault(e.getId(), Collections.emptyList()),
                        null))
                .toList();
        return PageResult.from(pageData, records);
    }

    public AdminResourceVO detail(Long id) {
        ResourceEntity entity = requireResource(id);
        Map<Long, List<TagSimpleVO>> tagMap = portalResourceService.loadTagsMap(List.of(id));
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
        return toAdminVO(entity, tags, fileTypes, files.stream().map(ResourceFileVO::from).toList());
    }

    @Transactional(rollbackFor = Exception.class)
    public AdminResourceVO create(ResourceCreateRequest req, String ip) {
        ResourceType rt = ResourceType.fromCode(req.getResourceType())
                .orElseThrow(() -> new BusinessException(ResultCode.BAD_REQUEST, "非法的资源类型: " + req.getResourceType()));
        int status = req.getStatus() == null ? ResourceStatus.DRAFT.getCode() : req.getStatus();
        if (!ResourceStatus.isValid(status)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "非法的资源状态: " + status);
        }

        String code = req.getResourceCode().trim();
        checkDuplicateCode(code, null);

        Long operatorId = StpUtil.getLoginIdAsLong();
        ResourceEntity entity = new ResourceEntity();
        entity.setResourceCode(code);
        entity.setName(req.getName().trim());
        entity.setDescription(req.getDescription());
        entity.setResourceTime(req.getResourceTime());
        entity.setYearStart(req.getYearStart());
        entity.setYearEnd(req.getYearEnd() != null ? req.getYearEnd() : req.getYearStart());
        entity.setResourceType(rt.getCode());
        entity.setCoverUrl(req.getCoverUrl());
        entity.setViewCount(0L);
        entity.setDownloadCount(0L);
        entity.setIsRecommended(Boolean.TRUE.equals(req.getIsRecommended()));
        entity.setExtInfo(req.getExtInfo() == null ? new LinkedHashMap<>() : req.getExtInfo());
        entity.setVectorStatus(VectorStatus.NONE.getCode());
        entity.setStatus(status);
        entity.setCreateBy(operatorId);
        entity.setUpdateBy(operatorId);

        resourceMapper.insert(entity);
        syncResourceTags(entity.getId(), req.getTagIds());

        if (req.getFiles() != null && !req.getFiles().isEmpty()) {
            int idx = 1;
            for (ResourceFileRequest fileReq : req.getFiles()) {
                ResourceFile rf = buildResourceFile(entity.getId(), fileReq, idx++);
                resourceFileMapper.insert(rf);
            }
        }

        auditLogService.record(operatorId, ActionType.CREATE, entity.getId(), null,
                Map.of("resourceCode", entity.getResourceCode(), "name", entity.getName()), ip);
        return detail(entity.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public AdminResourceVO update(Long id, ResourceUpdateRequest req, String ip) {
        ResourceEntity entity = requireResource(id);
        ResourceType rt = ResourceType.fromCode(req.getResourceType())
                .orElseThrow(() -> new BusinessException(ResultCode.BAD_REQUEST, "非法的资源类型: " + req.getResourceType()));

        String code = req.getResourceCode().trim();
        checkDuplicateCode(code, id);

        entity.setResourceCode(code);
        entity.setName(req.getName().trim());
        entity.setDescription(req.getDescription());
        entity.setResourceTime(req.getResourceTime());
        entity.setYearStart(req.getYearStart());
        entity.setYearEnd(req.getYearEnd() != null ? req.getYearEnd() : req.getYearStart());
        entity.setResourceType(rt.getCode());
        entity.setCoverUrl(req.getCoverUrl());
        if (req.getIsRecommended() != null) {
            entity.setIsRecommended(req.getIsRecommended());
        }
        if (req.getStatus() != null) {
            if (!ResourceStatus.isValid(req.getStatus())) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "非法的资源状态: " + req.getStatus());
            }
            entity.setStatus(req.getStatus());
        }
        if (req.getExtInfo() != null) {
            entity.setExtInfo(req.getExtInfo());
        }
        Long operatorId = StpUtil.getLoginIdAsLong();
        entity.setUpdateBy(operatorId);
        resourceMapper.updateById(entity);

        if (req.getTagIds() != null) {
            syncResourceTags(id, req.getTagIds());
        }

        auditLogService.record(operatorId, ActionType.UPDATE, id, null,
                Map.of("resourceCode", entity.getResourceCode(), "name", entity.getName()), ip);
        return detail(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status, String ip) {
        if (!ResourceStatus.isValid(status)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "非法的资源状态: " + status);
        }
        ResourceEntity entity = requireResource(id);
        Long operatorId = StpUtil.getLoginIdAsLong();
        entity.setStatus(status);
        entity.setUpdateBy(operatorId);
        resourceMapper.updateById(entity);

        auditLogService.record(operatorId, ActionType.UPDATE, id, null,
                Map.of("action", "STATUS", "status", status), ip);
    }

    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateStatus(List<Long> ids, Integer status, String ip) {
        if (!ResourceStatus.isValid(status)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "非法的资源状态: " + status);
        }
        Long operatorId = StpUtil.getLoginIdAsLong();
        for (Long id : ids) {
            ResourceEntity entity = resourceMapper.selectById(id);
            if (entity != null) {
                entity.setStatus(status);
                entity.setUpdateBy(operatorId);
                resourceMapper.updateById(entity);
            }
        }
        auditLogService.record(operatorId, ActionType.UPDATE, null, null,
                Map.of("action", "BATCH_STATUS", "ids", ids, "status", status), ip);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateRecommend(Long id, Boolean isRecommended, String ip) {
        ResourceEntity entity = requireResource(id);
        Long operatorId = StpUtil.getLoginIdAsLong();
        entity.setIsRecommended(Boolean.TRUE.equals(isRecommended));
        entity.setUpdateBy(operatorId);
        resourceMapper.updateById(entity);

        auditLogService.record(operatorId, ActionType.UPDATE, id, null,
                Map.of("action", "RECOMMEND", "isRecommended", Boolean.TRUE.equals(isRecommended)), ip);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, String ip) {
        ResourceEntity entity = requireResource(id);
        resourceContentMapper.delete(new LambdaQueryWrapper<ResourceContent>().eq(ResourceContent::getResourceId, id));
        resourceMapper.deleteById(id);

        Long operatorId = StpUtil.getLoginIdAsLong();
        auditLogService.record(operatorId, ActionType.DELETE, id, null,
                Map.of("resourceCode", entity.getResourceCode(), "name", entity.getName()), ip);
    }

    @Transactional(rollbackFor = Exception.class)
    public void batchDelete(List<Long> ids, String ip) {
        resourceContentMapper.delete(new LambdaQueryWrapper<ResourceContent>().in(ResourceContent::getResourceId, ids));
        resourceMapper.deleteByIds(ids);

        Long operatorId = StpUtil.getLoginIdAsLong();
        auditLogService.record(operatorId, ActionType.DELETE, null, null,
                Map.of("action", "BATCH_DELETE", "ids", ids), ip);
    }

    @Transactional(rollbackFor = Exception.class)
    public ResourceFileVO addFile(Long resourceId, ResourceFileRequest req, String ip) {
        requireResource(resourceId);
        ResourceFile rf = buildResourceFile(resourceId, req, req.getSortOrder() == null ? 0 : req.getSortOrder());
        resourceFileMapper.insert(rf);

        Long operatorId = StpUtil.getLoginIdAsLong();
        auditLogService.record(operatorId, ActionType.UPDATE, resourceId, null,
                Map.of("action", "ADD_FILE", "fileId", rf.getId(), "title", rf.getTitle()), ip);
        return ResourceFileVO.from(rf);
    }

    @Transactional(rollbackFor = Exception.class)
    public ResourceFileVO updateFile(Long fileId, ResourceFileRequest req, String ip) {
        ResourceFile rf = resourceFileMapper.selectById(fileId);
        if (rf == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "附件不存在");
        }
        FileType ft = FileType.fromCode(req.getFileType())
                .orElseThrow(() -> new BusinessException(ResultCode.BAD_REQUEST, "非法的文件类型: " + req.getFileType()));
        String linkType = normalizeLinkType(req.getLinkType());
        validateFileLink(linkType, req.getFilePath(), req.getExternalUrl());

        rf.setTitle(req.getTitle().trim());
        if (StringUtils.hasText(req.getOriginalName())) {
            rf.setOriginalName(req.getOriginalName().trim());
        }
        rf.setFileType(ft.getCode());
        rf.setLinkType(linkType);
        rf.setFilePath(LinkType.LOCAL.getCode().equals(linkType) ? req.getFilePath() : null);
        rf.setFileSize(LinkType.LOCAL.getCode().equals(linkType) ? req.getFileSize() : null);
        rf.setExternalUrl(LinkType.EXTERNAL.getCode().equals(linkType) ? req.getExternalUrl() : null);
        rf.setIsDownloadable(LinkType.LOCAL.getCode().equals(linkType) && Boolean.TRUE.equals(req.getIsDownloadable()));
        if (req.getSortOrder() != null) {
            rf.setSortOrder(req.getSortOrder());
        }
        resourceFileMapper.updateById(rf);

        Long operatorId = StpUtil.getLoginIdAsLong();
        auditLogService.record(operatorId, ActionType.UPDATE, rf.getResourceId(), null,
                Map.of("action", "UPDATE_FILE", "fileId", fileId), ip);
        return ResourceFileVO.from(rf);
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteFile(Long fileId, String ip) {
        ResourceFile rf = resourceFileMapper.selectById(fileId);
        if (rf == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "附件不存在");
        }
        resourceContentMapper.delete(new LambdaQueryWrapper<ResourceContent>().eq(ResourceContent::getFileId, fileId));
        resourceFileMapper.deleteById(fileId);

        Long operatorId = StpUtil.getLoginIdAsLong();
        auditLogService.record(operatorId, ActionType.DELETE, rf.getResourceId(), null,
                Map.of("action", "DELETE_FILE", "fileId", fileId, "title", rf.getTitle()), ip);
    }

    private ResourceFile buildResourceFile(Long resourceId, ResourceFileRequest req, int defaultOrder) {
        FileType ft = FileType.fromCode(req.getFileType())
                .orElseThrow(() -> new BusinessException(ResultCode.BAD_REQUEST, "非法的文件类型: " + req.getFileType()));
        String linkType = normalizeLinkType(req.getLinkType());
        validateFileLink(linkType, req.getFilePath(), req.getExternalUrl());

        ResourceFile rf = new ResourceFile();
        rf.setResourceId(resourceId);
        rf.setTitle(req.getTitle().trim());
        rf.setOriginalName(StringUtils.hasText(req.getOriginalName()) ? req.getOriginalName().trim() : req.getTitle().trim());
        rf.setFileType(ft.getCode());
        rf.setLinkType(linkType);
        if (LinkType.LOCAL.getCode().equals(linkType)) {
            rf.setFilePath(req.getFilePath().trim());
            rf.setFileSize(req.getFileSize());
            rf.setIsDownloadable(req.getIsDownloadable() == null || req.getIsDownloadable());
            rf.setPreviewStatus(ft == FileType.WORD ? PreviewStatus.CONVERTING.getCode() : PreviewStatus.READY.getCode());
        } else {
            rf.setExternalUrl(req.getExternalUrl().trim());
            rf.setIsDownloadable(false);
            rf.setPreviewStatus(PreviewStatus.NOT_NEEDED.getCode());
        }
        rf.setSortOrder(req.getSortOrder() != null ? req.getSortOrder() : defaultOrder);
        return rf;
    }

    private String normalizeLinkType(String raw) {
        if (!StringUtils.hasText(raw)) {
            return LinkType.LOCAL.getCode();
        }
        String upper = raw.trim().toUpperCase();
        if (!LinkType.LOCAL.getCode().equals(upper) && !LinkType.EXTERNAL.getCode().equals(upper)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "非法的附件来源类型: " + raw);
        }
        return upper;
    }

    private void validateFileLink(String linkType, String filePath, String externalUrl) {
        if (LinkType.LOCAL.getCode().equals(linkType) && !StringUtils.hasText(filePath)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "站内附件必须提供 filePath");
        }
        if (LinkType.EXTERNAL.getCode().equals(linkType) && !StringUtils.hasText(externalUrl)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "外部链接附件必须提供 externalUrl");
        }
    }

    private void syncResourceTags(Long resourceId, List<Long> tagIds) {
        resourceTagMapper.delete(new LambdaQueryWrapper<ResourceTag>().eq(ResourceTag::getResourceId, resourceId));
        if (tagIds == null || tagIds.isEmpty()) {
            return;
        }
        tagIds.stream().filter(Objects::nonNull).distinct().forEach(tid -> {
            ResourceTag rt = new ResourceTag();
            rt.setResourceId(resourceId);
            rt.setTagId(tid);
            resourceTagMapper.insert(rt);
        });
    }

    private void checkDuplicateCode(String code, Long excludeId) {
        LambdaQueryWrapper<ResourceEntity> qw = new LambdaQueryWrapper<ResourceEntity>()
                .eq(ResourceEntity::getResourceCode, code);
        if (excludeId != null) {
            qw.ne(ResourceEntity::getId, excludeId);
        }
        Long count = resourceMapper.selectCount(qw);
        if (count != null && count > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "资源编号已存在: " + code);
        }
    }

    private ResourceEntity requireResource(Long id) {
        ResourceEntity entity = resourceMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "资源不存在");
        }
        return entity;
    }

    private AdminResourceVO toAdminVO(ResourceEntity e, List<TagSimpleVO> tags,
                                      List<String> fileTypes, List<ResourceFileVO> files) {
        AdminResourceVO vo = new AdminResourceVO();
        vo.setId(e.getId());
        vo.setResourceCode(e.getResourceCode());
        vo.setName(e.getName());
        vo.setDescription(e.getDescription());
        vo.setResourceTime(e.getResourceTime());
        vo.setYearStart(e.getYearStart());
        vo.setYearEnd(e.getYearEnd());
        vo.setResourceType(e.getResourceType());
        vo.setFileTypes(fileTypes);
        vo.setCoverObjectKey(e.getCoverUrl());
        vo.setCoverUrl(minioStorageService.resolveAccessUrl(e.getCoverUrl()));
        vo.setViewCount(e.getViewCount() == null ? 0L : e.getViewCount());
        vo.setDownloadCount(e.getDownloadCount() == null ? 0L : e.getDownloadCount());
        vo.setIsRecommended(Boolean.TRUE.equals(e.getIsRecommended()));
        vo.setVectorStatus(e.getVectorStatus());
        vo.setStatus(e.getStatus());
        vo.setTags(tags);
        vo.setTagIds(tags.stream().map(TagSimpleVO::getId).toList());
        vo.setExtInfo(e.getExtInfo() == null ? Collections.emptyMap() : e.getExtInfo());
        vo.setFiles(files);
        vo.setCreateTime(e.getCreateTime());
        vo.setUpdateTime(e.getUpdateTime());
        return vo;
    }
}
