package kamil.dev.taskservice.domain.db;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * TaskRepository
 */
@Repository
public interface TaskRepository extends JpaRepository<TaskEntity, Long> {

}
