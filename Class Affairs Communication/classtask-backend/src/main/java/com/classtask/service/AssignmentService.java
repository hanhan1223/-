package com.classtask.service;

import com.classtask.model.dto.response.AssignmentResponse;
import java.util.List;

public interface AssignmentService {

    List<AssignmentResponse> assignToIndividual(Long taskId, List<Long> userIds);

    List<AssignmentResponse> assignToGroup(Long taskId, List<Long> groupIds);

    AssignmentResponse assignToClass(Long taskId);

    List<AssignmentResponse> getByTaskId(Long taskId);

    void delete(Long assignmentId);
}
