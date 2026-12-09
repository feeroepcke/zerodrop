package com.zerodrop.zerodrop.service;

import com.zerodrop.zerodrop.dto.response.ScoreQueueSummaryResponse;
import com.zerodrop.zerodrop.dto.response.ScoreResponse;
import com.zerodrop.zerodrop.dto.response.ScoreResumeResponse;
import com.zerodrop.zerodrop.exception.NotFoundException;
import com.zerodrop.zerodrop.mapper.ScoreMapper;
import com.zerodrop.zerodrop.model.Score;
import com.zerodrop.zerodrop.repository.ScoreRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class ScoreService {

    public static final String FILA_AGIR_AGORA = "Agir agora";
    public static final String FILA_ACAO_BARATA = "Ação barata";
    public static final String FILA_DEIXAR_QUIETO = "Deixar quieto";

    private static final Sort ORDEM_FILA = Sort.by(Sort.Direction.ASC, "posicao");
    private static final int MAX_PAGE_SIZE = 200;

    private final ScoreRepository scoreRepository;
    private final ScoreMapper scoreMapper;

    public ScoreService(ScoreRepository scoreRepository, ScoreMapper scoreMapper) {
        this.scoreRepository = scoreRepository;
        this.scoreMapper = scoreMapper;
    }

    public ScoreResponse findByCustomerId(String customerId) {
        return scoreRepository.findById(customerId)
                .map(scoreMapper::toResponse)
                .orElseThrow(() -> new NotFoundException("Score", customerId));
    }

    public List<ScoreResponse> findAll(
            String fila,
            String acaoSugerida,
            String busca,
            BigDecimal scoreMin,
            BigDecimal scoreMax
    ) {
        Specification<Score> spec = buildFilterSpec(fila, acaoSugerida, busca, scoreMin, scoreMax);
        return scoreRepository.findAll(spec, ORDEM_FILA)
                .stream()
                .map(scoreMapper::toResponse)
                .toList();
    }

    public Page<ScoreResumeResponse> findFila(
            String fila,
            String acaoSugerida,
            String busca,
            BigDecimal scoreMin,
            BigDecimal scoreMax,
            int page,
            int size
    ) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.clamp(size, 1, MAX_PAGE_SIZE);
        PageRequest pageable = PageRequest.of(safePage, safeSize, ORDEM_FILA);

        Specification<Score> spec = buildFilterSpec(fila, acaoSugerida, busca, scoreMin, scoreMax);
        return scoreRepository.findAll(spec, pageable)
                .map(scoreMapper::toResumo);
    }

    public ScoreResponse findNextInFocus(String fila, Integer aposPosicao) {
        boolean hasFila = fila != null && !fila.isBlank();
        Optional<Score> next;

        if (hasFila && aposPosicao != null) {
            next = scoreRepository.findFirstByFilaIgnoreCaseAndPosicaoGreaterThanOrderByPosicaoAsc(fila.trim(), aposPosicao);
        } else if (hasFila) {
            next = scoreRepository.findFirstByFilaIgnoreCaseOrderByPosicaoAsc(fila.trim());
        } else if (aposPosicao != null) {
            next = scoreRepository.findFirstByPosicaoGreaterThanOrderByPosicaoAsc(aposPosicao);
        } else {
            next = scoreRepository.findFirstByOrderByPosicaoAsc();
        }

        return next.map(scoreMapper::toResponse)
                .orElseThrow(() -> new NotFoundException("Próximo cliente na fila", aposPosicao != null ? "posição > " + aposPosicao : "início"));
    }

    public ScoreQueueSummaryResponse getResumoFila() {
        long total = scoreRepository.count();
        long agirAgora = scoreRepository.countByFilaIgnoreCase(FILA_AGIR_AGORA);
        long acaoBarata = scoreRepository.countByFilaIgnoreCase(FILA_ACAO_BARATA);
        long deixarQuieto = scoreRepository.countByFilaIgnoreCase(FILA_DEIXAR_QUIETO);

        Map<String, Long> porAcaoSugerida = new LinkedHashMap<>();
        for (Object[] row : scoreRepository.countGroupByAcaoSugerida()) {
            String acao = (String) row[0];
            Long quantidade = (Long) row[1];
            porAcaoSugerida.put(acao, quantidade);
        }

        return new ScoreQueueSummaryResponse(total, agirAgora, acaoBarata, deixarQuieto, porAcaoSugerida);
    }

    private Specification<Score> buildFilterSpec(
            String fila,
            String acaoSugerida,
            String busca,
            BigDecimal scoreMin,
            BigDecimal scoreMax
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (fila != null && !fila.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("fila")), fila.trim().toLowerCase(Locale.ROOT)));
            }
            if (acaoSugerida != null && !acaoSugerida.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("acaoSugerida")), acaoSugerida.trim().toLowerCase(Locale.ROOT)));
            }
            if (busca != null && !busca.isBlank()) {
                String pattern = "%" + busca.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("customerId")), pattern),
                        cb.like(cb.lower(root.get("fatorDominante")), pattern)
                ));
            }
            if (scoreMin != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("score"), scoreMin));
            }
            if (scoreMax != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("score"), scoreMax));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
