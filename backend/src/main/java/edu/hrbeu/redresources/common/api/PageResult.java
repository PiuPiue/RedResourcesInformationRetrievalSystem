package edu.hrbeu.redresources.common.api;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {

    private List<T> records;
    private long total;
    private long page;
    private long size;
    private long pages;

    public static <T> PageResult<T> of(List<T> records, long total, long page, long size) {
        long safeSize = size <= 0 ? 20 : size;
        long pages = (total + safeSize - 1) / safeSize;
        return new PageResult<>(records == null ? Collections.emptyList() : records, total, page, safeSize, pages);
    }

    public static <T> PageResult<T> from(IPage<?> pageObj, List<T> records) {
        return new PageResult<>(
                records == null ? Collections.emptyList() : records,
                pageObj.getTotal(),
                pageObj.getCurrent(),
                pageObj.getSize(),
                pageObj.getPages()
        );
    }
}
