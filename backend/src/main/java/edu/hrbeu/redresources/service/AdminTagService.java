package edu.hrbeu.redresources.service;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import edu.hrbeu.redresources.common.api.PageResult;
import edu.hrbeu.redresources.common.api.ResultCode;
import edu.hrbeu.redresources.common.enums.ActionType;
import edu.hrbeu.redresources.common.exception.BusinessException;
import edu.hrbeu.redresources.dto.admin.TagRequest;
import edu.hrbeu.redresources.entity.ResourceTag;
import edu.hrbeu.redresources.entity.Tag;
import edu.hrbeu.redresources.mapper.ResourceTagMapper;
import edu.hrbeu.redresources.mapper.TagMapper;
import edu.hrbeu.redresources.vo.portal.TagVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminTagService {

    private final TagMapper tagMapper;
    private final ResourceTagMapper resourceTagMapper;
    private final AuditLogService auditLogService;

    public PageResult<TagVO> list(String keyword, long page, long size) {
        String kw = StringUtils.hasText(keyword) ? keyword.trim() : null;
        List<TagVO> all = tagMapper.selectTagsWithCount(kw, false, null).stream()
                .map(PortalResourceService::mapTagVO)
                .toList();
        long safePage = Math.max(1, page);
        long safeSize = Math.min(200, Math.max(1, size));
        int from = (int) Math.min((safePage - 1) * safeSize, all.size());
        int to = (int) Math.min(from + safeSize, all.size());
        return PageResult.of(all.subList(from, to), all.size(), safePage, safeSize);
    }

    @Transactional(rollbackFor = Exception.class)
    public TagVO create(TagRequest req, String ip) {
        String name = req.getName().trim();
        checkDuplicateName(name, null);

        Tag tag = new Tag();
        tag.setName(name);
        tag.setDescription(req.getDescription());
        tagMapper.insert(tag);

        auditLogService.record(StpUtil.getLoginIdAsLong(), ActionType.CREATE, null, null,
                Map.of("target", "TAG", "tagId", tag.getId(), "name", name), ip);

        TagVO vo = new TagVO();
        vo.setId(tag.getId());
        vo.setName(tag.getName());
        vo.setDescription(tag.getDescription());
        vo.setResourceCount(0L);
        vo.setCreateTime(tag.getCreateTime());
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    public TagVO update(Long id, TagRequest req, String ip) {
        Tag tag = tagMapper.selectById(id);
        if (tag == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "标签不存在");
        }
        String name = req.getName().trim();
        checkDuplicateName(name, id);

        tag.setName(name);
        tag.setDescription(req.getDescription());
        tagMapper.updateById(tag);

        auditLogService.record(StpUtil.getLoginIdAsLong(), ActionType.UPDATE, null, null,
                Map.of("target", "TAG", "tagId", id, "name", name), ip);

        long count = resourceTagMapper.selectCount(new LambdaQueryWrapper<ResourceTag>().eq(ResourceTag::getTagId, id));
        TagVO vo = new TagVO();
        vo.setId(tag.getId());
        vo.setName(tag.getName());
        vo.setDescription(tag.getDescription());
        vo.setResourceCount(count);
        vo.setCreateTime(tag.getCreateTime());
        return vo;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, String ip) {
        Tag tag = tagMapper.selectById(id);
        if (tag == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "标签不存在");
        }
        resourceTagMapper.delete(new LambdaQueryWrapper<ResourceTag>().eq(ResourceTag::getTagId, id));
        tagMapper.deleteById(id);

        auditLogService.record(StpUtil.getLoginIdAsLong(), ActionType.DELETE, null, null,
                Map.of("target", "TAG", "tagId", id, "name", tag.getName()), ip);
    }

    private void checkDuplicateName(String name, Long excludeId) {
        LambdaQueryWrapper<Tag> qw = new LambdaQueryWrapper<Tag>().eq(Tag::getName, name);
        if (excludeId != null) {
            qw.ne(Tag::getId, excludeId);
        }
        Long count = tagMapper.selectCount(qw);
        if (count != null && count > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "标签名称已存在: " + name);
        }
    }
}
