package in.ashokit.app.listener;

import in.ashokit.app.command.CancelOrderCommand;
import in.ashokit.app.command.ConfirmOrderCommand;
import in.ashokit.app.command.ProcessPaymentCommand;
import in.ashokit.app.command.ReserveInventoryCommand;
import in.ashokit.app.event.*;
import in.ashokit.app.service.SagaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class SagaEventListener {
    @Autowired
    SagaService service;

    ObjectMapper mapper = new ObjectMapper();

    @KafkaListener(
            topics = "order-events", groupId = "orchestrator-group"
    )
    public void orderCreated(String json) {
        OrderCreatedEvent event = mapper.readValue(json, OrderCreatedEvent.class);
        service.saveState(event.getOrderId(), "ORDER_CREATED", "RUNNING");

        ReserveInventoryCommand cmd = new ReserveInventoryCommand(
                event.getOrderId(), event.getProductName(), event.getQuantity());

        service.sendCommand("inventory-new-commands", cmd);
    }

    @KafkaListener(
            topics = "inventory-events", groupId = "orchestrator-group"
    )
    public void inventoryReserved(String json) {
        if(json.contains("reason"))
            return;
        InventoryReservedEvent event = mapper.readValue(json, InventoryReservedEvent.class);
        service.saveState(event.getOrderId(), "INVENTORY_RESERVED", "RUNNING");

        ProcessPaymentCommand cmd = new ProcessPaymentCommand(event.getOrderId(), 50000.0);
        service.sendCommand("payment-commands", cmd);
    }

    @KafkaListener(
            topics = "payment-events", groupId = "orchestrator-group-1"
    )
    public void paymentCompleted(String json) {
        if(json.contains("reason")) {
            return;
        }

        PaymentCompletedEvent event = mapper.readValue(json, PaymentCompletedEvent.class);
        service.saveState(event.getOrderId(), "PAYMENT_COMPLETED", "RUNNING");

        ConfirmOrderCommand cmd = new ConfirmOrderCommand(event.getOrderId());
        service.sendCommand("order-confirm-commands", cmd);

        service.saveState(event.getOrderId(), "ORDER_COMPLETED", "SUCCESS");
    }

    @KafkaListener(
            topics = "payment-events", groupId = "orchestrator-group-2"
    )
    public void paymentFailed(String json) {
        if (!json.contains("reason")) {
            return;
        }

        PaymentFailedEvent event = mapper.readValue(json, PaymentFailedEvent.class);
        service.saveState(event.getOrderId(), "PAYMENT_FAILED", "FAILED");

        CancelOrderCommand cmd = new CancelOrderCommand(event.getOrderId());
        service.sendCommand("order-cancel-commands", cmd);
    }

    @KafkaListener(
            topics = "inventory-events", groupId = "orchestrator-group-3"
    )
    public void inventoryFailed(String json) {
        if (!json.contains("reason"))
            return;
        InventoryFailedEvent event = mapper.readValue(json, InventoryFailedEvent.class);
        service.saveState(event.getOrderId(), "INVENTORY_FAILED", "FAILED");

        CancelOrderCommand cmd = new CancelOrderCommand(event.getOrderId());
        service.sendCommand("order-cancel-commands", cmd);
    }
}
