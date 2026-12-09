package com.zerodrop.zerodrop.service;

import com.zerodrop.zerodrop.dto.request.CreateActionRequest;
import com.zerodrop.zerodrop.dto.request.UpdateActionRequest;
import com.zerodrop.zerodrop.dto.response.ActionResponse;
import com.zerodrop.zerodrop.exception.NotFoundException;
import com.zerodrop.zerodrop.mapper.ActionMapper;
import com.zerodrop.zerodrop.model.Action;
import com.zerodrop.zerodrop.model.ActionCatalog;
import com.zerodrop.zerodrop.repository.ActionCatalogRepository;
import com.zerodrop.zerodrop.repository.ActionRepository;
import com.zerodrop.zerodrop.repository.ClientRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class ActionService {

    private static final Sort ORDEM_RECENTE = Sort.by(
            Sort.Order.desc("data"),
            Sort.Order.desc("id")
    );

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
            throw new NotFoundException("Cliente", customerId);
        }

        ActionCatalog catalog = actionCatalogRepository.findByAcaoIgnoreCase(request.tipo().trim())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Tipo de ação inválido: '" + request.tipo() + "'. Utilize uma das ações cadastradas em /api/catalogo."
                ));

        OffsetDateTime data = request.data() != null ? request.data() : OffsetDateTime.now();
        String observacao = request.observacao() != null && !request.observacao().isBlank()
                ? request.observacao().trim()
                : null;

        Action action = new Action(
                customerId,
                catalog.getAcao(),
                data,
                request.responsavel().trim(),
                request.resultado().trim(),
                observacao
        );

        return actionMapper.toResponse(actionRepository.save(action));
    }

    @Transactional
    public ActionResponse update(Long id, UpdateActionRequest request) {
        Action action = actionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Ação", id));

        action.atualizar(request.resultado(), request.observacao());
        return actionMapper.toResponse(actionRepository.save(action));
    }

    public ActionResponse findById(Long id) {
        return actionRepository.findById(id)
                .map(actionMapper::toResponse)
                .orElseThrow(() -> new NotFoundException("Ação", id));
    }

    public List<ActionResponse> findByCustomerId(String customerId) {
        return actionRepository.findByCustomerIdOrderByDataDescIdDesc(customerId)
                .stream()
                .map(actionMapper::toResponse)
                .toList();
    }

    public List<ActionResponse> findAll(
            String customerId,
            String tipo,
            String responsavel,
            String resultado
    ) {
        Specification<Action> spec = buildFilterSpec(customerId, tipo, responsavel, resultado);
        return actionRepository.findAll(spec, ORDEM_RECENTE)
                .stream()
                .map(actionMapper::toResponse)
                .toList();
    }

    private Specification<Action> buildFilterSpec(
            String customerId,
            String tipo,
            String responsavel,
            String resultado
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (customerId != null && !customerId.isBlank()) {
                predicates.add(cb.equal(root.get("customerId"), customerId.trim()));
            }
            if (tipo != null && !tipo.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("tipo")), tipo.trim().toLowerCase(Locale.ROOT)));
            }
            if (responsavel != null && !responsavel.isBlank()) {
                String pattern = "%" + responsavel.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.like(cb.lower(root.get("responsavel")), pattern));
            }
            if (resultado != null && !resultado.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("resultado")), resultado.trim().toLowerCase(Locale.ROOT)));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
