package com.zerodrop.zerodrop.service;

import com.zerodrop.zerodrop.dto.response.ActionCatalogResponse;
import com.zerodrop.zerodrop.dto.response.ActionResponse;
import com.zerodrop.zerodrop.dto.response.ClientResponse;
import com.zerodrop.zerodrop.dto.response.ClientSheetResponse;
import com.zerodrop.zerodrop.dto.response.QueueItemResponse;
import com.zerodrop.zerodrop.dto.response.ScoreResponse;
import com.zerodrop.zerodrop.exception.NotFoundException;
import com.zerodrop.zerodrop.mapper.ActionCatalogMapper;
import com.zerodrop.zerodrop.mapper.ActionMapper;
import com.zerodrop.zerodrop.mapper.ClientMapper;
import com.zerodrop.zerodrop.mapper.ScoreMapper;
import com.zerodrop.zerodrop.model.Action;
import com.zerodrop.zerodrop.model.Client;
import com.zerodrop.zerodrop.model.Score;
import com.zerodrop.zerodrop.repository.ActionCatalogRepository;
import com.zerodrop.zerodrop.repository.ActionRepository;
import com.zerodrop.zerodrop.repository.ClientRepository;
import com.zerodrop.zerodrop.repository.QueueRepository;
import com.zerodrop.zerodrop.repository.ScoreRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class QueueService {

    private static final Sort ORDEM_FILA = Sort.by(Sort.Direction.ASC, "posicao");
    private static final int MAX_PAGE_SIZE = 200;

    private final QueueRepository queueRepository;
    private final ClientRepository clientRepository;
    private final ScoreRepository scoreRepository;
    private final ActionRepository actionRepository;
    private final ActionCatalogRepository actionCatalogRepository;
    private final ClientMapper clientMapper;
    private final ScoreMapper scoreMapper;
    private final ActionMapper actionMapper;
    private final ActionCatalogMapper actionCatalogMapper;

    public QueueService(
            QueueRepository queueRepository,
            ClientRepository clientRepository,
            ScoreRepository scoreRepository,
            ActionRepository actionRepository,
            ActionCatalogRepository actionCatalogRepository,
            ClientMapper clientMapper,
            ScoreMapper scoreMapper,
            ActionMapper actionMapper,
            ActionCatalogMapper actionCatalogMapper
    ) {
        this.queueRepository = queueRepository;
        this.clientRepository = clientRepository;
        this.scoreRepository = scoreRepository;
        this.actionRepository = actionRepository;
        this.actionCatalogRepository = actionCatalogRepository;
        this.clientMapper = clientMapper;
        this.scoreMapper = scoreMapper;
        this.actionMapper = actionMapper;
        this.actionCatalogMapper = actionCatalogMapper;
    }

    public Page<QueueItemResponse> findFila(
            String fila,
            String acaoSugerida,
            String contract,
            String internetService,
            String busca,
            BigDecimal scoreMin,
            BigDecimal scoreMax,
            int page,
            int size
    ) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.clamp(size, 1, MAX_PAGE_SIZE);
        PageRequest pageable = PageRequest.of(safePage, safeSize, ORDEM_FILA);

        Page<QueueRepository.QueueRow> rows = queueRepository.findQueue(
                fila, acaoSugerida, contract, internetService, busca, scoreMin, scoreMax, pageable
        );

        Map<String, String> ultimoResultadoPorCliente = carregarUltimoResultado(rows.getContent());

        return rows.map(row -> {
            Score s = row.score();
            Client c = row.client();
            return new QueueItemResponse(
                    s.getCustomerId(),
                    s.getScore(),
                    s.getPosicao(),
                    s.getFatorDominante(),
                    s.getAcaoSugerida(),
                    s.getFila(),
                    c.getContract(),
                    c.getInternetService(),
                    c.getTenure(),
                    c.getMonthlyCharges(),
                    ultimoResultadoPorCliente.get(s.getCustomerId())
            );
        });
    }

    public ClientSheetResponse findFicha(String customerId) {
        Client client = clientRepository.findById(customerId)
                .orElseThrow(() -> new NotFoundException("Cliente", customerId));

        ClientResponse clientResponse = clientMapper.toResponse(client);

        ScoreResponse scoreResponse = scoreRepository.findById(customerId)
                .map(scoreMapper::toResponse)
                .orElse(null);

        ActionCatalogResponse acaoDetalhes = null;
        if (scoreResponse != null && scoreResponse.acaoSugerida() != null && !scoreResponse.acaoSugerida().isBlank()) {
            acaoDetalhes = actionCatalogRepository.findByAcaoIgnoreCase(scoreResponse.acaoSugerida())
                    .map(actionCatalogMapper::toResponse)
                    .orElse(null);
        }

        List<ActionResponse> historico = actionRepository.findByCustomerIdOrderByDataDescIdDesc(customerId)
                .stream()
                .map(actionMapper::toResponse)
                .toList();

        return new ClientSheetResponse(clientResponse, scoreResponse, acaoDetalhes, historico);
    }

    private Map<String, String> carregarUltimoResultado(List<QueueRepository.QueueRow> rows) {
        if (rows.isEmpty()) {
            return Map.of();
        }
        List<String> customerIds = rows.stream()
                .map(r -> r.score().getCustomerId())
                .toList();

        Map<String, String> resultados = new HashMap<>();
        for (Action action : actionRepository.findByCustomerIdInOrderByDataDescIdDesc(customerIds)) {
            resultados.putIfAbsent(action.getCustomerId(), action.getResultado());
        }
        return resultados;
    }
}
