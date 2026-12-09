package com.zerodrop.zerodrop.repository;

import com.zerodrop.zerodrop.model.Score;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ScoreRepository extends JpaRepository<Score, String>, JpaSpecificationExecutor<Score> {

    List<Score> findAllByOrderByPosicaoAsc();

    Page<Score> findAllByOrderByPosicaoAsc(Pageable pageable);

    List<Score> findByFilaIgnoreCaseOrderByPosicaoAsc(String fila);

    Optional<Score> findFirstByOrderByPosicaoAsc();

    Optional<Score> findFirstByPosicaoGreaterThanOrderByPosicaoAsc(Integer posicao);

    Optional<Score> findFirstByFilaIgnoreCaseOrderByPosicaoAsc(String fila);

    Optional<Score> findFirstByFilaIgnoreCaseAndPosicaoGreaterThanOrderByPosicaoAsc(String fila, Integer posicao);

    long countByFilaIgnoreCase(String fila);

    @Query("SELECT s.acaoSugerida, COUNT(s) FROM Score s WHERE s.acaoSugerida IS NOT NULL GROUP BY s.acaoSugerida")
    List<Object[]> countGroupByAcaoSugerida();
}
