package com.zerodrop.zerodrop.repository;

import com.zerodrop.zerodrop.model.Action;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;

public interface ActionRepository extends JpaRepository<Action, Long>, JpaSpecificationExecutor<Action> {

    List<Action> findByCustomerIdOrderByDateDescIdDesc(String customerId);

    List<Action> findByCustomerIdInOrderByDateDescIdDesc(Collection<String> customerIds);

    long countByDateGreaterThanEqual(OffsetDateTime start);

    @Query("SELECT a.outcome, COUNT(a) FROM Action a GROUP BY a.outcome")
    List<Object[]> countGroupByOutcome();
}
