package com.pixellabs.reservation.infrastructure.orchestration;

import com.pixellabs.libs.eventbus.events.PaymentIntentFailedIntegrationEvent;
import com.pixellabs.libs.eventbus.events.PaymentIntentSucceededIntegrationEvent;
import com.pixellabs.reservation.infrastructure.orchestration.models.BookingSagaRequest;
import com.pixellabs.reservation.infrastructure.orchestration.models.BookingSagaStatus;
import io.temporal.workflow.QueryMethod;
import io.temporal.workflow.SignalMethod;
import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;

@WorkflowInterface
public interface BookingSagaWorkflow {
    @WorkflowMethod
    BookingSagaStatus execute(BookingSagaRequest request);

    @SignalMethod
    void onPaymentIntentSucceeded(PaymentIntentSucceededIntegrationEvent event);

    @SignalMethod
    void onPaymentIntentFailed(PaymentIntentFailedIntegrationEvent event);

    @QueryMethod
    BookingSagaStatus getStatus();
}
