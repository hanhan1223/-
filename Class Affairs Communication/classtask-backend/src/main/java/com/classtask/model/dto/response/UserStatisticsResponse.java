package com.classtask.model.dto.response;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class UserStatisticsResponse {

    private Overview overview;
    private List<CategoryStatisticsResponse> byCategory;

    @Data
    public static class Overview {
        private Long total;
        private Long pending;
        private Long inProgress;
        private Long completed;
        private Long overdue;

        @SuppressWarnings("unchecked")
        public static Overview fromMap(Map<String, Object> map) {
            if (map == null) return new Overview();
            Overview ov = new Overview();
            ov.setTotal(ClassStatisticsResponse.toLong(map.get("total")));
            ov.setPending(ClassStatisticsResponse.toLong(map.get("pending")));
            ov.setInProgress(ClassStatisticsResponse.toLong(map.get("in_progress")));
            ov.setCompleted(ClassStatisticsResponse.toLong(map.get("completed")));
            ov.setOverdue(ClassStatisticsResponse.toLong(map.get("overdue")));
            return ov;
        }
    }

    public static UserStatisticsResponse fromMaps(
            Map<String, Object> overviewMap,
            List<Map<String, Object>> categoryMaps) {
        UserStatisticsResponse resp = new UserStatisticsResponse();
        if (overviewMap != null) {
            resp.setOverview(Overview.fromMap(overviewMap));
        }
        resp.setByCategory(CategoryStatisticsResponse.fromMaps(categoryMaps));
        return resp;
    }
}
