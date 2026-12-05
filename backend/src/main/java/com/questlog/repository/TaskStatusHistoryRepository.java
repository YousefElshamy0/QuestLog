package com.questlog.repository;

import com.questlog.model.TaskStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TaskStatusHistoryRepository extends JpaRepository<TaskStatusHistory, Long> {

    @Query("""
            select h from TaskStatusHistory h
            join fetch h.changedBy
            where h.task.id = :taskId
            order by h.changedAt asc, h.id asc
            """)
    List<TaskStatusHistory> findByTaskId(@Param("taskId") Long taskId);

    /** Bulk delete; clears the persistence context so no stale history objects stay in memory. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from TaskStatusHistory h where h.task.id = :taskId")
    void deleteByTaskId(@Param("taskId") Long taskId);
}
