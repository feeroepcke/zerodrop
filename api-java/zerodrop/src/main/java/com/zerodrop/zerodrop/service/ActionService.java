package com.zerodrop.zerodrop.service;

import com.zerodrop.zerodrop.dto.request.CreateActionRequest;
import com.zerodrop.zerodrop.dto.request.UpdateActionRequest;
import com.zerodrop.zerodrop.dto.response.ActionEffectivenessByTypeResponse;
import com.zerodrop.zerodrop.dto.response.ActionEffectivenessResponse;
import com.zerodrop.zerodrop.dto.response.ActionResponse;
import com.zerodrop.zerodrop.exception.NotFoundException;
import com.zerodrop.zerodrop.mapper.ActionMapper;
import com.zerodrop.zerodrop.model.Action;
import com.zerodrop.zerodrop.model.ActionCatalog;
import com.zerodrop.zerodrop.model.Client;
import com.zerodrop.zerodrop.repository.ActionCatalogRepository;
import com.zerodrop.zerodrop.repository.ActionRepository;
import com.zerodrop.zerodrop.repository.ClientRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class ActionService {

    private static final Sort MOST_RECENT_ORDER = Sort.by(
            Sort.Order.desc("date"),
            Sort.Order.desc("id")
    );

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private final ActionRepository actionRepository;
    private final ActionCatalogRepository actionCatalogRepository;
    private final ClientRepository clientRepository;
    private final ActionMapper actionMapper;

    public ActionService(
            ActionRepository actionRepository,
            ActionCatalogRepository actionCatalogRepository,
            ClientRepository clientRepository,
            ActionMapper actionMapper
    ) {
        this.actionRepository = actionRepository;
        this.actionCatalogRepository = actionCatalogRepository;
        this.clientRepository = clientRepository;
        this.actionMapper = actionMapper;
    }

    @Transactional
    public ActionResponse create(CreateActionRequest request) {
        String customerId = request.customerId().trim();
        if (!clientRepository.existsById(customerId)) {
            throw new NotFoundException("Client", customerId);
        }

        ActionCatalog catalog = actionCatalogRepository.findByActionIgnoreCase(request.type().trim())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Invalid action type: '" + request.type() + "'. Use one of the actions registered in /api/catalog."
                ));

        OffsetDateTime date = request.date() != null ? request.date() : OffsetDateTime.now();
        String notes = request.notes() != null && !request.notes().isBlank()
                ? request.notes().trim()
                : null;

        Action action = new Action(
                customerId,
                catalog.getAction(),
                date,
                request.owner().trim(),
                request.outcome().trim(),
                notes
        );

        return actionMapper.toResponse(actionRepository.save(action));
    }

    @Transactional
    public ActionResponse update(Long id, UpdateActionRequest request) {
        Action action = actionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Action", id));

        action.update(request.outcome(), request.notes());
        return actionMapper.toResponse(actionRepository.save(action));
    }

    public ActionResponse findById(Long id) {
        return actionRepository.findById(id)
                .map(actionMapper::toResponse)
                .orElseThrow(() -> new NotFoundException("Action", id));
    }

    public List<ActionResponse> findByCustomerId(String customerId) {
        return actionRepository.findByCustomerIdOrderByDateDescIdDesc(customerId)
                .stream()
                .map(actionMapper::toResponse)
                .toList();
    }

    public List<ActionResponse> findAll(
            String customerId,
            String type,
            String owner,
            String outcome
    ) {
        Specification<Action> spec = buildFilterSpec(customerId, type, owner, outcome);
        return actionRepository.findAll(spec, MOST_RECENT_ORDER)
                .stream()
                .map(actionMapper::toResponse)
                .toList();
    }

    public ActionEffectivenessResponse getEffectiveness() {
        List<Action> actions = actionRepository.findAll();
        List<ActionCatalog> catalog = actionCatalogRepository.findAllByOrderByActionAsc();

        Map<String, TypeStats> statsByType = new LinkedHashMap<>();
        for (ActionCatalog item : catalog) {
            statsByType.put(item.getAction(), new TypeStats(item.getAction()));
        }

        long totalConcluded = 0;
        long totalRetained = 0;
        Set<String> retainedCustomerIds = new LinkedHashSet<>();

        for (Action action : actions) {
            TypeStats stats = statsByType.computeIfAbsent(action.getType(), TypeStats::new);
            stats.totalActions++;

            if (ActionOutcomeClassifier.isRetained(action.getOutcome())) {
                totalConcluded++;
                totalRetained++;
                stats.totalConcluded++;
                stats.totalRetained++;
                retainedCustomerIds.add(action.getCustomerId());
            } else if (ActionOutcomeClassifier.isNotRetained(action.getOutcome())) {
                totalConcluded++;
                stats.totalConcluded++;
            }
        }

        BigDecimal preservedRevenue = calculatePreservedRevenue(retainedCustomerIds);
        BigDecimal retentionRate = calculateRate(totalRetained, totalConcluded);
        BigDecimal retentionRatePercent = calculatePercent(totalRetained, totalConcluded);

        List<ActionEffectivenessByTypeResponse> byActionType = statsByType.values().stream()
                .map(s -> new ActionEffectivenessByTypeResponse(
                        s.type,
                        s.totalActions,
                        s.totalConcluded,
                        s.totalRetained,
                        calculateRate(s.totalRetained, s.totalConcluded),
                        calculatePercent(s.totalRetained, s.totalConcluded)
                ))
                .sorted(Comparator
                        .comparing((ActionEffectivenessByTypeResponse r) -> r.successRate() == null)
                        .thenComparing(ActionEffectivenessByTypeResponse::successRate, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(Comparator.comparingLong(ActionEffectivenessByTypeResponse::totalConcluded).reversed())
                        .thenComparing(ActionEffectivenessByTypeResponse::type))
                .toList();

        return new ActionEffectivenessResponse(
                actions.size(),
                totalConcluded,
                totalRetained,
                retentionRate,
                retentionRatePercent,
                preservedRevenue,
                byActionType
        );
    }

    private BigDecimal calculatePreservedRevenue(Set<String> retainedCustomerIds) {
        if (retainedCustomerIds.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal total = BigDecimal.ZERO;
        for (Client client : clientRepository.findAllById(retainedCustomerIds)) {
            if (client.getMonthlyCharges() != null) {
                total = total.add(client.getMonthlyCharges());
            }
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateRate(long retained, long concluded) {
        if (concluded == 0) {
            return null;
        }
        return BigDecimal.valueOf(retained)
                .divide(BigDecimal.valueOf(concluded), 4, RoundingMode.HALF_UP);
    }

    private BigDecimal calculatePercent(long retained, long concluded) {
        if (concluded == 0) {
            return null;
        }
        return BigDecimal.valueOf(retained)
                .multiply(HUNDRED)
                .divide(BigDecimal.valueOf(concluded), 2, RoundingMode.HALF_UP);
    }

    private static final class TypeStats {
        final String type;
        long totalActions;
        long totalConcluded;
        long totalRetained;

        TypeStats(String type) {
            this.type = type;
        }
    }

    private Specification<Action> buildFilterSpec(
            String customerId,
            String type,
            String owner,
            String outcome
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (customerId != null && !customerId.isBlank()) {
                predicates.add(cb.equal(root.get("customerId"), customerId.trim()));
            }
            if (type != null && !type.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("type")), type.trim().toLowerCase(Locale.ROOT)));
            }
            if (owner != null && !owner.isBlank()) {
                String pattern = "%" + owner.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.like(cb.lower(root.get("owner")), pattern));
            }
            if (outcome != null && !outcome.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("outcome")), outcome.trim().toLowerCase(Locale.ROOT)));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
