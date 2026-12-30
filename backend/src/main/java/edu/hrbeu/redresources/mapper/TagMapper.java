package edu.hrbeu.redresources.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import edu.hrbeu.redresources.entity.Tag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface TagMapper extends BaseMapper<Tag> {

    List<Map<String, Object>> selectTagsWithCount(
            @Param("keyword") String keyword,
            @Param("publishedOnly") boolean publishedOnly,
            @Param("limit") Integer limit
    );

    List<Map<String, Object>> selectTagsByResourceIds(@Param("resourceIds") List<Long> resourceIds);
}
