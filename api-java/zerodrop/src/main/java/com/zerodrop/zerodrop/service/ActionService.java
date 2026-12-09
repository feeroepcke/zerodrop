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
import java.text.Normalizer;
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

    private static final Sort ORDEM_RECENTE = Sort.by(
            Sort.Order.desc("data"),
            Sort.Order.desc("id")
    );

    private static final BigDecimal CEM = new BigDecimal("100");
    private static final Set<String> RESULTADOS_RETIDOS = Set.of(
            "retido", "retida", "salvo", "sucesso", "aceitou"
    );
    private static final Set<String> RESULTADOS_NAO_RETIDOS = Set.of(
            "cancelou", "cancelado", "cancelada", "perdido", "perdida", "recusou", "nao retido", "nao retida"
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

    public ActionEffectivenessResponse getEfetividade() {
        List<Action> acoes = actionRepository.findAll();
        List<ActionCatalog> catalogo = actionCatalogRepository.findAllByOrderByAcaoAsc();

        Map<String, TipoStats> statsPorTipo = new LinkedHashMap<>();
        for (ActionCatalog item : catalogo) {
            statsPorTipo.put(item.getAcao(), new TipoStats(item.getAcao()));
        }

        long totalConcluidas = 0;
        long totalRetidos = 0;
        Set<String> clientesRetidos = new LinkedHashSet<>();

        for (Action acao : acoes) {
            TipoStats stats = statsPorTipo.computeIfAbsent(acao.getTipo(), TipoStats::new);
            stats.totalAcoes++;

            String resultadoNorm = normalizarTexto(acao.getResultado());
            if (RESULTADOS_RETIDOS.contains(resultadoNorm)) {
                totalConcluidas++;
                totalRetidos++;
                stats.totalConcluidas++;
                stats.totalRetidos++;
                clientesRetidos.add(acao.getCustomerId());
            } else if (RESULTADOS_NAO_RETIDOS.contains(resultadoNorm)) {
                totalConcluidas++;
                stats.totalConcluidas++;
            }
        }

        BigDecimal receitaPreservada = calcularReceitaPreservada(clientesRetidos);
        BigDecimal taxaRetencao = calcularTaxa(totalRetidos, totalConcluidas);
        BigDecimal taxaRetencaoPercentual = calcularPercentual(totalRetidos, totalConcluidas);

        List<ActionEffectivenessByTypeResponse> porTipoAcao = statsPorTipo.values().stream()
                .map(s -> new ActionEffectivenessByTypeResponse(
                        s.tipo,
                        s.totalAcoes,
                        s.totalConcluidas,
                        s.totalRetidos,
                        calcularTaxa(s.totalRetidos, s.totalConcluidas),
                        calcularPercentual(s.totalRetidos, s.totalConcluidas)
                ))
                .sorted(Comparator
                        .comparing((ActionEffectivenessByTypeResponse r) -> r.taxaSucesso() == null)
                        .thenComparing(ActionEffectivenessByTypeResponse::taxaSucesso, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(Comparator.comparingLong(ActionEffectivenessByTypeResponse::totalConcluidas).reversed())
                        .thenComparing(ActionEffectivenessByTypeResponse::tipo))
                .toList();

        return new ActionEffectivenessResponse(
                acoes.size(),
                totalConcluidas,
                totalRetidos,
                taxaRetencao,
                taxaRetencaoPercentual,
                receitaPreservada,
                porTipoAcao
        );
    }

    private BigDecimal calcularReceitaPreservada(Set<String> clientesRetidos) {
        if (clientesRetidos.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal total = BigDecimal.ZERO;
        for (Client client : clientRepository.findAllById(clientesRetidos)) {
            if (client.getMonthlyCharges() != null) {
                total = total.add(client.getMonthlyCharges());
            }
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calcularTaxa(long retidos, long concluidas) {
        if (concluidas == 0) {
            return null;
        }
        return BigDecimal.valueOf(retidos)
                .divide(BigDecimal.valueOf(concluidas), 4, RoundingMode.HALF_UP);
    }

    private BigDecimal calcularPercentual(long retidos, long concluidas) {
        if (concluidas == 0) {
            return null;
        }
        return BigDecimal.valueOf(retidos)
                .multiply(CEM)
                .divide(BigDecimal.valueOf(concluidas), 2, RoundingMode.HALF_UP);
    }

    private String normalizarTexto(String valor) {
        if (valor == null) {
            return "";
        }
        String semAcento = Normalizer.normalize(valor.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
        return semAcento.toLowerCase(Locale.ROOT);
    }

    private static final class TipoStats {
        final String tipo;
        long totalAcoes;
        long totalConcluidas;
        long totalRetidos;

        TipoStats(String tipo) {
            this.tipo = tipo;
        }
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
