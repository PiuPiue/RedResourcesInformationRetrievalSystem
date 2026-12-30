package edu.hrbeu.redresources.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import edu.hrbeu.redresources.entity.SysLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface SysLogMapper extends BaseMapper<SysLog> {

    List<Map<String, Object>> selectHotSearchKeywords(
            @Param("since") LocalDateTime since,
            @Param("limit") int limit
    );

    List<Map<String, Object>> selectResourceRanking(
            @Param("actionType") String actionType,
            @Param("since") LocalDateTime since,
            @Param("limit") int limit
    );

    List<Map<String, Object>> selectDailyTrend(@Param("since") LocalDateTime since);
}
