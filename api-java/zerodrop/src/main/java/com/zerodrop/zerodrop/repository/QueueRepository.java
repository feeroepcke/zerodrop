package com.zerodrop.zerodrop.repository;

import com.zerodrop.zerodrop.model.Action;
import com.zerodrop.zerodrop.model.Client;
import com.zerodrop.zerodrop.model.Score;
import com.zerodrop.zerodrop.service.ActionOutcomeClassifier;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.AbstractQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

@Repository
public class QueueRepository {

    public record QueueRow(Score score, Client client) {}

    @PersistenceContext
    private EntityManager entityManager;

    public Page<QueueRow> findQueue(
            String queue,
            String suggestedAction,
            String contract,
            String internetService,
            String approachStatus,
            String search,
            BigDecimal scoreMin,
            BigDecimal scoreMax,
            Pageable pageable
    ) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        CriteriaQuery<QueueRow> dataQuery = cb.createQuery(QueueRow.class);
        Root<Score> scoreRoot = dataQuery.from(Score.class);
        Join<Score, Client> clientJoin = scoreRoot.join("client", JoinType.INNER);

        List<Predicate> dataPredicates = buildPredicates(
                cb, dataQuery, scoreRoot, clientJoin,
                queue, suggestedAction, contract, internetService, approachStatus, search, scoreMin, scoreMax
        );
        dataQuery.select(cb.construct(QueueRow.class, scoreRoot, clientJoin))
                .where(dataPredicates.toArray(Predicate[]::new))
                .orderBy(cb.asc(scoreRoot.get("position")));

        List<QueueRow> rows = entityManager.createQuery(dataQuery)
                .setFirstResult((int) pageable.getOffset())
                .setMaxResults(pageable.getPageSize())
                .getResultList();

        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<Score> countScoreRoot = countQuery.from(Score.class);
        Join<Score, Client> countClientJoin = countScoreRoot.join("client", JoinType.INNER);

        List<Predicate> countPredicates = buildPredicates(
                cb, countQuery, countScoreRoot, countClientJoin,
                queue, suggestedAction, contract, internetService, approachStatus, search, scoreMin, scoreMax
        );
        countQuery.select(cb.count(countScoreRoot))
                .where(countPredicates.toArray(Predicate[]::new));

        long total = entityManager.createQuery(countQuery).getSingleResult();

        return new PageImpl<>(rows, pageable, total);
    }

    public Optional<QueueRow> findNextInFocus(String queue, Integer afterPosition, boolean onlyUnapproached) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        CriteriaQuery<QueueRow> dataQuery = cb.createQuery(QueueRow.class);
        Root<Score> scoreRoot = dataQuery.from(Score.class);
        Join<Score, Client> clientJoin = scoreRoot.join("client", JoinType.INNER);

        List<Predicate> predicates = buildFocusPredicates(cb, dataQuery, scoreRoot, queue, afterPosition, onlyUnapproached);
        dataQuery.select(cb.construct(QueueRow.class, scoreRoot, clientJoin))
                .where(predicates.toArray(Predicate[]::new))
                .orderBy(cb.asc(scoreRoot.get("position")));

        return entityManager.createQuery(dataQuery)
                .setMaxResults(1)
                .getResultList()
                .stream()
                .findFirst();
    }

    public long countRemainingInFocus(String queue, boolean onlyUnapproached) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<Score> scoreRoot = countQuery.from(Score.class);
        scoreRoot.join("client", JoinType.INNER);

        List<Predicate> predicates = buildFocusPredicates(cb, countQuery, scoreRoot, queue, null, onlyUnapproached);
        countQuery.select(cb.count(scoreRoot))
                .where(predicates.toArray(Predicate[]::new));

        return entityManager.createQuery(countQuery).getSingleResult();
    }

    private List<Predicate> buildFocusPredicates(
            CriteriaBuilder cb,
            AbstractQuery<?> query,
            Root<Score> scoreRoot,
            String queue,
            Integer afterPosition,
            boolean onlyUnapproached
    ) {
        List<Predicate> predicates = new ArrayList<>();

        if (queue != null && !queue.isBlank()) {
            predicates.add(cb.equal(cb.lower(scoreRoot.get("queue")), queue.trim().toLowerCase(Locale.ROOT)));
        }
        if (afterPosition != null) {
            predicates.add(cb.greaterThan(scoreRoot.get("position"), afterPosition));
        }
        if (onlyUnapproached) {
            predicates.add(cb.not(existsAnyAction(cb, query, scoreRoot)));
        }

        return predicates;
    }

    private List<Predicate> buildPredicates(
            CriteriaBuilder cb,
            AbstractQuery<?> query,
            Root<Score> scoreRoot,
            Join<Score, Client> clientJoin,
            String queue,
            String suggestedAction,
            String contract,
            String internetService,
            String approachStatus,
            String search,
            BigDecimal scoreMin,
            BigDecimal scoreMax
    ) {
        List<Predicate> predicates = new ArrayList<>();

        if (queue != null && !queue.isBlank()) {
            predicates.add(cb.equal(cb.lower(scoreRoot.get("queue")), queue.trim().toLowerCase(Locale.ROOT)));
        }
        if (suggestedAction != null && !suggestedAction.isBlank()) {
            predicates.add(cb.equal(cb.lower(scoreRoot.get("suggestedAction")), suggestedAction.trim().toLowerCase(Locale.ROOT)));
        }
        if (contract != null && !contract.isBlank()) {
            predicates.add(cb.equal(cb.lower(clientJoin.get("contract")), contract.trim().toLowerCase(Locale.ROOT)));
        }
        if (internetService != null && !internetService.isBlank()) {
            predicates.add(cb.equal(cb.lower(clientJoin.get("internetService")), internetService.trim().toLowerCase(Locale.ROOT)));
        }
        if (approachStatus != null && !approachStatus.isBlank()) {
            predicates.add(buildStatusPredicate(cb, query, scoreRoot, approachStatus));
        }
        if (search != null && !search.isBlank()) {
            String pattern = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
            predicates.add(cb.or(
                    cb.like(cb.lower(scoreRoot.get("customerId")), pattern),
                    cb.like(cb.lower(scoreRoot.get("dominantFactor")), pattern)
            ));
        }
        if (scoreMin != null) {
            predicates.add(cb.greaterThanOrEqualTo(scoreRoot.get("score"), scoreMin));
        }
        if (scoreMax != null) {
            predicates.add(cb.lessThanOrEqualTo(scoreRoot.get("score"), scoreMax));
        }

        return predicates;
    }

    private Predicate buildStatusPredicate(
            CriteriaBuilder cb,
            AbstractQuery<?> query,
            Root<Score> scoreRoot,
            String approachStatus
    ) {
        String norm = ActionOutcomeClassifier.normalize(approachStatus);
        return switch (norm) {
            case "not_approached", "not approached", "no_approach", "no approach",
                 "sem_abordagem", "sem abordagem", "nao_abordado", "nao abordado" ->
                    cb.not(existsAnyAction(cb, query, scoreRoot));
            case "approached", "abordado" ->
                    existsAnyAction(cb, query, scoreRoot);
            case "pending", "pendente" ->
                    cb.or(
                            cb.not(existsAnyAction(cb, query, scoreRoot)),
                            existsLatestActionWithOutcomeIn(cb, query, scoreRoot, Set.of("pending", "pendente"))
                    );
            case "concluded", "completed", "concluida", "concluido" ->
                    existsLatestActionWithOutcomeIn(cb, query, scoreRoot, ActionOutcomeClassifier.CONCLUDED_OUTCOMES_RAW_LOWER);
            default ->
                    existsLatestActionWithOutcomeIn(cb, query, scoreRoot, Set.of(approachStatus.trim().toLowerCase(Locale.ROOT)));
        };
    }

    private Predicate existsAnyAction(CriteriaBuilder cb, AbstractQuery<?> query, Root<Score> scoreRoot) {
        Subquery<Long> sub = query.subquery(Long.class);
        Root<Action> actionRoot = sub.from(Action.class);
        sub.select(cb.literal(1L))
                .where(cb.equal(actionRoot.get("customerId"), scoreRoot.get("customerId")));
        return cb.exists(sub);
    }

    private Predicate existsLatestActionWithOutcomeIn(
            CriteriaBuilder cb,
            AbstractQuery<?> query,
            Root<Score> scoreRoot,
            Set<String> outcomesLower
    ) {
        Subquery<Long> latestSub = query.subquery(Long.class);
        Root<Action> actionRoot = latestSub.from(Action.class);

        Subquery<OffsetDateTime> maxDateSub = latestSub.subquery(OffsetDateTime.class);
        Root<Action> maxDateRoot = maxDateSub.from(Action.class);
        maxDateSub.select(cb.greatest(maxDateRoot.<OffsetDateTime>get("date")))
                .where(cb.equal(maxDateRoot.get("customerId"), scoreRoot.get("customerId")));

        Subquery<Long> maxIdSub = latestSub.subquery(Long.class);
        Root<Action> maxIdRoot = maxIdSub.from(Action.class);
        maxIdSub.select(cb.max(maxIdRoot.get("id")))
                .where(
                        cb.equal(maxIdRoot.get("customerId"), scoreRoot.get("customerId")),
                        cb.equal(maxIdRoot.get("date"), maxDateSub)
                );

        latestSub.select(cb.literal(1L))
                .where(
                        cb.equal(actionRoot.get("customerId"), scoreRoot.get("customerId")),
                        cb.equal(actionRoot.get("id"), maxIdSub),
                        cb.lower(actionRoot.get("outcome")).in(outcomesLower)
                );

        return cb.exists(latestSub);
    }
}
