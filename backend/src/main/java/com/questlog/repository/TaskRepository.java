package com.questlog.repository;

import com.questlog.model.Task;
import com.questlog.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    /** Both filters are optional: a null value means "any". */
    @Query("""
            select t from Task t
            join fetch t.assignee
            join fetch t.createdBy
            where (:status is null or t.status = :status)
              and (:assigneeId is null or t.assignee.id = :assigneeId)
            order by t.dueDate asc, t.id asc
            """)
    List<Task> search(@Param("status") TaskStatus status, @Param("assigneeId") Long assigneeId);

    long countByStatus(TaskStatus status);

    long countByAssigneeIdAndStatus(Long assigneeId, TaskStatus status);
}
