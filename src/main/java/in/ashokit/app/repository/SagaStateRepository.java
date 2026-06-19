package in.ashokit.app.repository;

import in.ashokit.app.entity.SagaState;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SagaStateRepository extends JpaRepository<SagaState,Long> {
}
