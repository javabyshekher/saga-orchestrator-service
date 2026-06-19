package in.ashokit.app.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class OrderCreatedEvent {
    private Long orderId;
    private String productName;
    private Integer quantity;
}
