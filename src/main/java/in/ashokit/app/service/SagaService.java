package in.ashokit.app.service;

import in.ashokit.app.entity.SagaState;
import in.ashokit.app.repository.SagaStateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class SagaService {
    private final SagaStateRepository repository;
    private final KafkaTemplate<String,String> kafkaTemplate;

    private final ObjectMapper mapper = new ObjectMapper();

    public void saveState(
            Long orderId,
            String step,
            String status) {

        SagaState state =
                repository
                        .findById(orderId)
                        .orElse(new SagaState());

        state.setOrderId(orderId);
        state.setCurrentStep(step);
        state.setStatus(status);

        repository.save(state);
    }

    public void sendCommand(
            String topic,
            Object command) {

        kafkaTemplate.send(
                topic,
                mapper.writeValueAsString(
                        command
                )
        );
    }
}
