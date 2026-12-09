package com.zerodrop.zerodrop.repository;

import com.zerodrop.zerodrop.model.Client;
import com.zerodrop.zerodrop.model.Score;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Repository
public class QueueRepository {

    public record QueueRow(Score score, Client client) {}

    @PersistenceContext
    private EntityManager entityManager;

    public Page<QueueRow> findQueue(
            String fila,
            String acaoSugerida,
            String contract,
            String internetService,
            String busca,
            BigDecimal scoreMin,
            BigDecimal scoreMax,
            Pageable pageable
    ) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        CriteriaQuery<QueueRow> dataQuery = cb.createQuery(QueueRow.class);
        Root<Score> scoreRoot = dataQuery.from(Score.class);
        Join<Score, Client> clientJoin = scoreRoot.join("client", JoinType.INNER);

        List<Predicate> dataPredicates = buildPredicates(
                cb, scoreRoot, clientJoin, fila, acaoSugerida, contract, internetService, busca, scoreMin, scoreMax
        );
        dataQuery.select(cb.construct(QueueRow.class, scoreRoot, clientJoin))
                .where(dataPredicates.toArray(Predicate[]::new))
                .orderBy(cb.asc(scoreRoot.get("posicao")));

        List<QueueRow> rows = entityManager.createQuery(dataQuery)
                .setFirstResult((int) pageable.getOffset())
                .setMaxResults(pageable.getPageSize())
                .getResultList();

        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<Score> countScoreRoot = countQuery.from(Score.class);
        Join<Score, Client> countClientJoin = countScoreRoot.join("client", JoinType.INNER);

        List<Predicate> countPredicates = buildPredicates(
                cb, countScoreRoot, countClientJoin, fila, acaoSugerida, contract, internetService, busca, scoreMin, scoreMax
        );
        countQuery.select(cb.count(countScoreRoot))
                .where(countPredicates.toArray(Predicate[]::new));

        long total = entityManager.createQuery(countQuery).getSingleResult();

        return new PageImpl<>(rows, pageable, total);
    }

    private List<Predicate> buildPredicates(
            CriteriaBuilder cb,
            Root<Score> scoreRoot,
            Join<Score, Client> clientJoin,
            String fila,
            String acaoSugerida,
            String contract,
            String internetService,
            String busca,
            BigDecimal scoreMin,
            BigDecimal scoreMax
    ) {
        List<Predicate> predicates = new ArrayList<>();

        if (fila != null && !fila.isBlank()) {
            predicates.add(cb.equal(cb.lower(scoreRoot.get("fila")), fila.trim().toLowerCase(Locale.ROOT)));
        }
        if (acaoSugerida != null && !acaoSugerida.isBlank()) {
            predicates.add(cb.equal(cb.lower(scoreRoot.get("acaoSugerida")), acaoSugerida.trim().toLowerCase(Locale.ROOT)));
        }
        if (contract != null && !contract.isBlank()) {
            predicates.add(cb.equal(cb.lower(clientJoin.get("contract")), contract.trim().toLowerCase(Locale.ROOT)));
        }
        if (internetService != null && !internetService.isBlank()) {
            predicates.add(cb.equal(cb.lower(clientJoin.get("internetService")), internetService.trim().toLowerCase(Locale.ROOT)));
        }
        if (busca != null && !busca.isBlank()) {
            String pattern = "%" + busca.trim().toLowerCase(Locale.ROOT) + "%";
            predicates.add(cb.or(
                    cb.like(cb.lower(scoreRoot.get("customerId")), pattern),
                    cb.like(cb.lower(scoreRoot.get("fatorDominante")), pattern)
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
}
