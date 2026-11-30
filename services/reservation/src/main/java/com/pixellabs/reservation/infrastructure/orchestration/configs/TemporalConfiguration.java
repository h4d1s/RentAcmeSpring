package com.pixellabs.reservation.infrastructure.orchestration.configs;

import com.pixellabs.reservation.infrastructure.orchestration.BookingSagaWorkflowImpl;
import com.pixellabs.reservation.infrastructure.orchestration.activities.BookingActivities;
import com.pixellabs.reservation.infrastructure.orchestration.models.WorkflowConstants;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowClientOptions;
import io.temporal.serviceclient.WorkflowServiceStubs;
import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TemporalConfiguration {
    @Bean
    public WorkflowClient workflowClient(
        WorkflowServiceStubs serviceStubs,
        TemporalProperties properties) {
        return WorkflowClient.newInstance(
            serviceStubs,
            WorkflowClientOptions.newBuilder()
                .setNamespace(properties.namespace())
                .build()
        );
    }

    @Bean(initMethod = "start", destroyMethod = "shutdown")
    public WorkerFactory workerFactory(
        WorkflowClient client,
        BookingActivities activities) {
        WorkerFactory factory = WorkerFactory.newInstance(client);
        Worker worker = factory.newWorker(
            WorkflowConstants.TASK_QUEUE
        );
        worker.registerWorkflowImplementationTypes(
            BookingSagaWorkflowImpl.class
        );
        worker.registerActivitiesImplementations(activities);

        return factory;
    }
}
