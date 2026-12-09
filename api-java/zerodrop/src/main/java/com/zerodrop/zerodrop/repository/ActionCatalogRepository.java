package com.zerodrop.zerodrop.repository;

import com.zerodrop.zerodrop.model.ActionCatalog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ActionCatalogRepository extends JpaRepository<ActionCatalog, String> {

    List<ActionCatalog> findAllByOrderByActionAsc();

    Optional<ActionCatalog> findByActionIgnoreCase(String action);
}
