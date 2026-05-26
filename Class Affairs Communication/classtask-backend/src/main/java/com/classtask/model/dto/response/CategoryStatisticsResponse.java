package com.classtask.model.dto.response;

import lombok.Data;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Data
public class CategoryStatisticsResponse {

    private String category;
    private Long total;
    private Long completed;
    private Long overdue;

    @SuppressWarnings("unchecked")
    public static CategoryStatisticsResponse fromMap(Map<String, Object> map) {
        CategoryStatisticsResponse resp = new CategoryStatisticsResponse();
        resp.setCategory((String) map.get("category"));
        resp.setTotal(ClassStatisticsResponse.toLong(map.get("total")));
        resp.setCompleted(ClassStatisticsResponse.toLong(map.get("completed")));
        resp.setOverdue(ClassStatisticsResponse.toLong(map.get("overdue")));
        return resp;
    }

    public static List<CategoryStatisticsResponse> fromMaps(List<Map<String, Object>> maps) {
        if (maps == null) return List.of();
        List<CategoryStatisticsResponse> list = new ArrayList<>();
        for (Map<String, Object> map : maps) {
            list.add(fromMap(map));
        }
        return list;
    }
}
