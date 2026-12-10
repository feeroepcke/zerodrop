package com.zerodrop.zerodrop.repository;

import com.zerodrop.zerodrop.model.Score;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ScoreRepository extends JpaRepository<Score, String>, JpaSpecificationExecutor<Score> {

    List<Score> findAllByOrderByPositionAsc();

    Page<Score> findAllByOrderByPositionAsc(Pageable pageable);

    List<Score> findByQueueIgnoreCaseOrderByPositionAsc(String queue);

    Optional<Score> findFirstByOrderByPositionAsc();

    Optional<Score> findFirstByPositionGreaterThanOrderByPositionAsc(Integer position);

    Optional<Score> findFirstByQueueIgnoreCaseOrderByPositionAsc(String queue);

    Optional<Score> findFirstByQueueIgnoreCaseAndPositionGreaterThanOrderByPositionAsc(String queue, Integer position);

    long countByQueueIgnoreCase(String queue);

    @Query("SELECT s.suggestedAction, COUNT(s) FROM Score s WHERE s.suggestedAction IS NOT NULL GROUP BY s.suggestedAction")
    List<Object[]> countGroupBySuggestedAction();

    @Query("""
            SELECT COUNT(s) FROM Score s
            WHERE LOWER(s.queue) = LOWER(:queue)
              AND NOT EXISTS (SELECT 1 FROM Action a WHERE a.customerId = s.customerId)
            """)
    long countByQueueWithoutActions(@Param("queue") String queue);

    @Query("""
            SELECT COUNT(s) FROM Score s
            WHERE NOT EXISTS (SELECT 1 FROM Action a WHERE a.customerId = s.customerId)
            """)
    long countWithoutActions();
}
