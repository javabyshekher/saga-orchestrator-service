package in.ashokit.app.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "t_saga_state")
@NoArgsConstructor
@AllArgsConstructor
@Data
public class SagaState {
    @Id
    private Long orderId;

    private String currentStep;

    private String status;
}
