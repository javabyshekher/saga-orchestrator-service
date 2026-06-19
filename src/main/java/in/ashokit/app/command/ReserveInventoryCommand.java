package in.ashokit.app.command;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class ReserveInventoryCommand {
    private Long orderId;
    private String productName;
    private Integer quantity;
}
