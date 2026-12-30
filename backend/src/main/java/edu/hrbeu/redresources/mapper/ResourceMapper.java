package edu.hrbeu.redresources.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import edu.hrbeu.redresources.entity.ResourceEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

@Mapper
public interface ResourceMapper extends BaseMapper<ResourceEntity> {

    IPage<ResourceEntity> searchPortalResources(
            Page<ResourceEntity> page,
            @Param("keyword") String keyword,
            @Param("resourceType") String resourceType,
            @Param("fileType") String fileType,
            @Param("tagIds") List<Long> tagIds,
            @Param("yearStart") Integer yearStart,
            @Param("yearEnd") Integer yearEnd,
            @Param("sort") String sort
    );

    IPage<ResourceEntity> searchAdminResources(
            Page<ResourceEntity> page,
            @Param("keyword") String keyword,
            @Param("resourceType") String resourceType,
            @Param("status") Integer status,
            @Param("isRecommended") Boolean isRecommended,
            @Param("tagId") Long tagId
    );

    @Update("UPDATE resource SET view_count = view_count + 1 WHERE id = #{id} AND is_deleted = 0")
    int incrementViewCount(@Param("id") Long id);

    @Update("UPDATE resource SET download_count = download_count + 1 WHERE id = #{id} AND is_deleted = 0")
    int incrementDownloadCount(@Param("id") Long id);

    List<Map<String, Object>> countByCategory(@Param("publishedOnly") boolean publishedOnly);

    List<ResourceEntity> selectRelatedResources(
            @Param("excludeId") Long excludeId,
            @Param("tagIds") List<Long> tagIds,
            @Param("resourceType") String resourceType,
            @Param("limit") int limit
    );
}
