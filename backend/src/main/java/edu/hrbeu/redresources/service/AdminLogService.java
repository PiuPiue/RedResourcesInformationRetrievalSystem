package edu.hrbeu.redresources.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import edu.hrbeu.redresources.common.api.PageResult;
import edu.hrbeu.redresources.entity.SysLog;
import edu.hrbeu.redresources.entity.SysUser;
import edu.hrbeu.redresources.mapper.SysLogMapper;
import edu.hrbeu.redresources.mapper.SysUserMapper;
import edu.hrbeu.redresources.vo.admin.SysLogVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminLogService {

    private final SysLogMapper sysLogMapper;
    private final SysUserMapper sysUserMapper;

    public PageResult<SysLogVO> page(Long userId, String actionType, Long resourceId, String keyword,
                                     LocalDateTime startTime, LocalDateTime endTime, long page, long size) {
        long safePage = Math.max(1, page);
        long safeSize = Math.min(100, Math.max(1, size));

        LambdaQueryWrapper<SysLog> qw = new LambdaQueryWrapper<>();
        if (userId != null) {
            qw.eq(SysLog::getUserId, userId);
        }
        if (StringUtils.hasText(actionType)) {
            qw.eq(SysLog::getActionType, actionType.trim().toUpperCase());
        }
        if (resourceId != null) {
            qw.eq(SysLog::getResourceId, resourceId);
        }
        if (StringUtils.hasText(keyword)) {
            qw.like(SysLog::getKeyword, keyword.trim());
        }
        if (startTime != null) {
            qw.ge(SysLog::getCreateTime, startTime);
        }
        if (endTime != null) {
            qw.le(SysLog::getCreateTime, endTime);
        }
        qw.orderByDesc(SysLog::getCreateTime, SysLog::getId);

        Page<SysLog> pageData = sysLogMapper.selectPage(new Page<>(safePage, safeSize), qw);
        List<SysLog> logs = pageData.getRecords();
        if (logs.isEmpty()) {
            return PageResult.from(pageData, Collections.emptyList());
        }

        List<Long> userIds = logs.stream().map(SysLog::getUserId).filter(Objects::nonNull).distinct().toList();
        Map<Long, SysUser> userMap = userIds.isEmpty()
                ? Collections.emptyMap()
                : sysUserMapper.selectByIds(userIds).stream()
                .collect(Collectors.toMap(SysUser::getId, Function.identity()));

        List<SysLogVO> records = logs.stream().map(l -> {
            SysLogVO vo = new SysLogVO();
            vo.setId(l.getId());
            vo.setUserId(l.getUserId());
            SysUser u = l.getUserId() == null ? null : userMap.get(l.getUserId());
            if (u != null) {
                vo.setUserName(u.getName());
                vo.setUserNumber(u.getNumber());
            }
            vo.setActionType(l.getActionType());
            vo.setResourceId(l.getResourceId());
            vo.setKeyword(l.getKeyword());
            vo.setDetail(l.getDetail());
            vo.setIp(l.getIp());
            vo.setCreateTime(l.getCreateTime());
            return vo;
        }).toList();
        return PageResult.from(pageData, records);
    }
}
