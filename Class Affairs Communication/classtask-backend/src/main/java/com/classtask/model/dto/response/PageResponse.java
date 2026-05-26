package com.classtask.model.dto.response;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageResponse<T> {

    private List<T> records;
    private long total;
    private long page;
    private long size;
    private long pages;

    public static <T> PageResponse<T> from(IPage<?> page, List<T> records) {
        return new PageResponse<>(records, page.getTotal(),
                page.getCurrent(), page.getSize(), page.getPages());
    }
}
