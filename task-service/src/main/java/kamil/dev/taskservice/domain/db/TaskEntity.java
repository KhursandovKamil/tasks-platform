package kamil.dev.taskservice.domain.db;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import kamil.dev.common.db.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.SuperBuilder;

/**
 * TaskEntity
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
@Entity
@Table(name = "tasks")
public class TaskEntity extends BaseEntity {

    @Column(name = "name", nullable = false, updatable = true)
    private String name;

    @Column(name = "description", nullable = true, updatable = true, columnDefinition = "TEXT")
    private String description;

    @Column(name = "start_date", nullable = false, updatable = false)
    private LocalDateTime startDate;

    @Column(name = "end_date", nullable = false, updatable = false)
    private LocalDateTime endDate;

    @Column(name = "is_completed", nullable = false, updatable = true)
    private Boolean completed;

    @Column(name = "assignee_id", nullable = true, updatable = true)
    private Long assigneeId;
}
