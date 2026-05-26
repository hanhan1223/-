package com.classtask.model.dto.response;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class ClassStatisticsResponse {

    private Overview overview;
    private List<CategoryStatisticsResponse> byCategory;
    private List<OverdueStatisticsResponse> overdue;

    @Data
    public static class Overview {
        private Long total;
        private Long pending;
        private Long inProgress;
        private Long completed;
        private Long overdue;
        private BigDecimal completionRate;

        @SuppressWarnings("unchecked")
        public static Overview fromMap(Map<String, Object> map) {
            Overview ov = new Overview();
            ov.setTotal(toLong(map.get("total")));
            ov.setPending(toLong(map.get("pending")));
            ov.setInProgress(toLong(map.get("in_progress")));
            ov.setCompleted(toLong(map.get("completed")));
            ov.setOverdue(toLong(map.get("overdue")));
            Object rate = map.get("completion_rate");
            if (rate instanceof BigDecimal bd) ov.setCompletionRate(bd);
            else if (rate != null) ov.setCompletionRate(new BigDecimal(rate.toString()));
            return ov;
        }
    }

    public static ClassStatisticsResponse fromMaps(
            Map<String, Object> overviewMap,
            List<Map<String, Object>> categoryMaps,
            List<Map<String, Object>> overdueMaps) {
        ClassStatisticsResponse resp = new ClassStatisticsResponse();
        if (overviewMap != null) {
            resp.setOverview(Overview.fromMap(overviewMap));
        }
        resp.setByCategory(CategoryStatisticsResponse.fromMaps(categoryMaps));
        resp.setOverdue(OverdueStatisticsResponse.fromMaps(overdueMaps));
        return resp;
    }

    static Long toLong(Object obj) {
        if (obj == null) return 0L;
        if (obj instanceof Long l) return l;
        if (obj instanceof Number n) return n.longValue();
        return Long.parseLong(obj.toString());
    }
}
