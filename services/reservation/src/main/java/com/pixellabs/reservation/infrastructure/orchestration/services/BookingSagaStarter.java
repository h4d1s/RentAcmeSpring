package com.pixellabs.reservation.infrastructure.orchestration.services;

import com.pixellabs.reservation.infrastructure.orchestration.BookingSagaWorkflow;
import com.pixellabs.reservation.infrastructure.orchestration.models.BookingSagaRequest;
import com.pixellabs.reservation.infrastructure.orchestration.models.WorkflowConstants;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BookingSagaStarter {
    private final WorkflowClient workflowClient;

    public void start(BookingSagaRequest request) {
        String workflowId = WorkflowConstants.BOOKING_WORKFLOW_ID_PREFIX + request.correlateId();
        WorkflowOptions options = WorkflowOptions.newBuilder()
            .setWorkflowId(workflowId)
            .setTaskQueue(WorkflowConstants.TASK_QUEUE)
            .build();
        BookingSagaWorkflow workflow =
            workflowClient.newWorkflowStub(
                BookingSagaWorkflow.class,
                options
            );
        WorkflowClient.start(workflow::execute, request);
    }
}
