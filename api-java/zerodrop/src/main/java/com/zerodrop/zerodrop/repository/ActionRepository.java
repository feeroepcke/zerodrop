package com.zerodrop.zerodrop.repository;

import com.zerodrop.zerodrop.model.Action;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;

public interface ActionRepository extends JpaRepository<Action, Long>, JpaSpecificationExecutor<Action> {

    List<Action> findByCustomerIdOrderByDataDescIdDesc(String customerId);

    List<Action> findByCustomerIdInOrderByDataDescIdDesc(Collection<String> customerIds);
}
