package com.classtask.model.dto.response;

import lombok.Data;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Data
public class OverdueStatisticsResponse {

    private String category;
    private Long overdueCount;

    @SuppressWarnings("unchecked")
    public static OverdueStatisticsResponse fromMap(Map<String, Object> map) {
        OverdueStatisticsResponse resp = new OverdueStatisticsResponse();
        resp.setCategory((String) map.get("category"));
        resp.setOverdueCount(ClassStatisticsResponse.toLong(map.get("overdue_count")));
        return resp;
    }

    public static List<OverdueStatisticsResponse> fromMaps(List<Map<String, Object>> maps) {
        if (maps == null) return List.of();
        List<OverdueStatisticsResponse> list = new ArrayList<>();
        for (Map<String, Object> map : maps) {
            list.add(fromMap(map));
        }
        return list;
    }
}
