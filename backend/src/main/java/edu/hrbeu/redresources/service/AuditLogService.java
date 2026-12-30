package edu.hrbeu.redresources.service;

import edu.hrbeu.redresources.common.enums.ActionType;
import edu.hrbeu.redresources.entity.SysLog;
import edu.hrbeu.redresources.mapper.SysLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final SysLogMapper sysLogMapper;

    @Async
    public void record(Long userId, ActionType actionType, Long resourceId, String keyword,
                       Map<String, Object> detail, String ip) {
        try {
            SysLog logEntry = new SysLog();
            logEntry.setUserId(userId);
            logEntry.setActionType(actionType.getCode());
            logEntry.setResourceId(resourceId);
            logEntry.setKeyword(keyword);
            logEntry.setDetail(detail);
            logEntry.setIp(ip);
            sysLogMapper.insert(logEntry);
        } catch (Exception e) {
            log.warn("异步写入审计日志失败: action={}, err={}", actionType, e.getMessage());
        }
    }
}
