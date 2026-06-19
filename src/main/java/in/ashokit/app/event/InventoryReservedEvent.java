package in.ashokit.app.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class InventoryReservedEvent {
    private Long orderId;
    private String productName;
}
