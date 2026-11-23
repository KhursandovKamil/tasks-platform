package kamil.services.task.domain.db;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * TaskRepository
 */
@Repository
public interface TaskRepository extends JpaRepository<TaskEntity, Long> {

    @Query(nativeQuery = true, value = """
                SELECT t.* FROM tasks t
                WHERE (
                    CAST(:filterByAssignee AS boolean) = FALSE
                    OR (CAST(:filterByAssignee AS boolean) = TRUE AND CAST(:assigneeId AS bigint) IS NULL AND t.assignee_id IS NULL)
                    OR (CAST(:filterByAssignee AS boolean) = TRUE AND CAST(:assigneeId AS bigint) IS NOT NULL AND t.assignee_id = CAST(:assigneeId AS bigint))
                  )
                  AND (
                    CAST(:startDate AS timestamp) IS NULL AND CAST(:endDate AS timestamp) IS NULL
                    OR (CAST(:startDate AS timestamp) IS NOT NULL AND CAST(:endDate AS timestamp) IS NULL AND t.start_date >= CAST(:startDate AS timestamp))
                    OR (CAST(:startDate AS timestamp) IS NULL AND CAST(:endDate AS timestamp) IS NOT NULL AND t.end_date <= CAST(:endDate AS timestamp))
                    OR (CAST(:startDate AS timestamp) IS NOT NULL AND CAST(:endDate AS timestamp) IS NOT NULL AND t.start_date >= CAST(:startDate AS timestamp) AND t.end_date <= CAST(:endDate AS timestamp))
                  )
                  AND (CAST(:completed AS boolean) IS NULL OR t.is_completed = CAST(:completed AS boolean))
                  AND (CAST(:match AS text) IS NULL OR LOWER(t.name) LIKE CONCAT('%', LOWER(CAST(:match AS text)), '%') OR LOWER(t.description) LIKE CONCAT('%', LOWER(CAST(:match AS text)), '%'))
                ORDER BY t.start_date ASC, t.end_date ASC
            """)
    List<TaskEntity> findTasks(
            @Param("assigneeId") Long assigneeId,
            @Param("filterByAssignee") boolean filterByAssignee,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("completed") Boolean completed,
            @Param("match") String match);
}
