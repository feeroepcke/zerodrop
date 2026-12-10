package com.zerodrop.zerodrop.service;

import com.zerodrop.zerodrop.dto.response.ScoreQueueSummaryResponse;
import com.zerodrop.zerodrop.dto.response.ScoreResponse;
import com.zerodrop.zerodrop.dto.response.ScoreSummaryResponse;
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

    public static final String QUEUE_ACT_NOW = "Agir agora";
    public static final String QUEUE_LOW_COST = "Ação barata";
    public static final String QUEUE_LEAVE_ALONE = "Deixar quieto";

    private static final Sort QUEUE_ORDER = Sort.by(Sort.Direction.ASC, "position");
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
            String queue,
            String suggestedAction,
            String search,
            BigDecimal scoreMin,
            BigDecimal scoreMax
    ) {
        Specification<Score> spec = buildFilterSpec(queue, suggestedAction, search, scoreMin, scoreMax);
        return scoreRepository.findAll(spec, QUEUE_ORDER)
                .stream()
                .map(scoreMapper::toResponse)
                .toList();
    }

    public Page<ScoreSummaryResponse> findQueue(
            String queue,
            String suggestedAction,
            String search,
            BigDecimal scoreMin,
            BigDecimal scoreMax,
            int page,
            int size
    ) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.clamp(size, 1, MAX_PAGE_SIZE);
        PageRequest pageable = PageRequest.of(safePage, safeSize, QUEUE_ORDER);

        Specification<Score> spec = buildFilterSpec(queue, suggestedAction, search, scoreMin, scoreMax);
        return scoreRepository.findAll(spec, pageable)
                .map(scoreMapper::toSummary);
    }

    public ScoreResponse findNextInFocus(String queue, Integer afterPosition) {
        boolean hasQueue = queue != null && !queue.isBlank();
        Optional<Score> next;

        if (hasQueue && afterPosition != null) {
            next = scoreRepository.findFirstByQueueIgnoreCaseAndPositionGreaterThanOrderByPositionAsc(queue.trim(), afterPosition);
        } else if (hasQueue) {
            next = scoreRepository.findFirstByQueueIgnoreCaseOrderByPositionAsc(queue.trim());
        } else if (afterPosition != null) {
            next = scoreRepository.findFirstByPositionGreaterThanOrderByPositionAsc(afterPosition);
        } else {
            next = scoreRepository.findFirstByOrderByPositionAsc();
        }

        return next.map(scoreMapper::toResponse)
                .orElseThrow(() -> new NotFoundException(
                        "Next client in queue",
                        afterPosition != null ? "position > " + afterPosition : "start"
                ));
    }

    public ScoreQueueSummaryResponse getQueueSummary() {
        long total = scoreRepository.count();
        long actNow = scoreRepository.countByQueueIgnoreCase(QUEUE_ACT_NOW);
        long lowCost = scoreRepository.countByQueueIgnoreCase(QUEUE_LOW_COST);
        long leaveAlone = scoreRepository.countByQueueIgnoreCase(QUEUE_LEAVE_ALONE);

        Map<String, Long> bySuggestedAction = new LinkedHashMap<>();
        for (Object[] row : scoreRepository.countGroupBySuggestedAction()) {
            String action = (String) row[0];
            Long count = (Long) row[1];
            bySuggestedAction.put(action, count);
        }

        return new ScoreQueueSummaryResponse(total, actNow, lowCost, leaveAlone, bySuggestedAction);
    }

    private Specification<Score> buildFilterSpec(
            String queue,
            String suggestedAction,
            String search,
            BigDecimal scoreMin,
            BigDecimal scoreMax
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (queue != null && !queue.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("queue")), queue.trim().toLowerCase(Locale.ROOT)));
            }
            if (suggestedAction != null && !suggestedAction.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("suggestedAction")), suggestedAction.trim().toLowerCase(Locale.ROOT)));
            }
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("customerId")), pattern),
                        cb.like(cb.lower(root.get("dominantFactor")), pattern)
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
