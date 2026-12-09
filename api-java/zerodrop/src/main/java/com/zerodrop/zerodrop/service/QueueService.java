package com.zerodrop.zerodrop.service;

import com.zerodrop.zerodrop.dto.response.ActionCatalogResponse;
import com.zerodrop.zerodrop.dto.response.ActionResponse;
import com.zerodrop.zerodrop.dto.response.ClientResponse;
import com.zerodrop.zerodrop.dto.response.ClientSheetResponse;
import com.zerodrop.zerodrop.dto.response.FocusNextClientResponse;
import com.zerodrop.zerodrop.dto.response.QueueItemResponse;
import com.zerodrop.zerodrop.dto.response.QueueSummaryResponse;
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
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class QueueService {

    private static final Sort QUEUE_ORDER = Sort.by(Sort.Direction.ASC, "position");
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

    public Page<QueueItemResponse> findQueue(
            String queue,
            String suggestedAction,
            String contract,
            String internetService,
            String approachStatus,
            String search,
            BigDecimal scoreMin,
            BigDecimal scoreMax,
            int page,
            int size
    ) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.clamp(size, 1, MAX_PAGE_SIZE);
        PageRequest pageable = PageRequest.of(safePage, safeSize, QUEUE_ORDER);

        Page<QueueRepository.QueueRow> rows = queueRepository.findQueue(
                queue, suggestedAction, contract, internetService, approachStatus, search, scoreMin, scoreMax, pageable
        );

        Map<String, String> latestOutcomeByCustomer = loadLatestOutcome(rows.getContent());

        return rows.map(row -> {
            Score s = row.score();
            Client c = row.client();
            return new QueueItemResponse(
                    s.getCustomerId(),
                    s.getScore(),
                    s.getPosition(),
                    s.getDominantFactor(),
                    s.getSuggestedAction(),
                    s.getQueue(),
                    c.getContract(),
                    c.getInternetService(),
                    c.getTenure(),
                    c.getMonthlyCharges(),
                    latestOutcomeByCustomer.get(s.getCustomerId())
            );
        });
    }

    public QueueSummaryResponse getSummary() {
        long totalClients = scoreRepository.count();
        long actNow = scoreRepository.countByQueueIgnoreCase(ScoreService.QUEUE_ACT_NOW);
        long lowCostAction = scoreRepository.countByQueueIgnoreCase(ScoreService.QUEUE_LOW_COST);
        long leaveAlone = scoreRepository.countByQueueIgnoreCase(ScoreService.QUEUE_LEAVE_ALONE);
        long highRiskNotApproached = scoreRepository.countByQueueWithoutActions(ScoreService.QUEUE_ACT_NOW);
        long clientsWithoutApproach = scoreRepository.countWithoutActions();

        long concludedApproaches = 0;
        long pendingApproaches = 0;
        for (Object[] row : actionRepository.countGroupByOutcome()) {
            String outcome = (String) row[0];
            long count = ((Number) row[1]).longValue();
            if (ActionOutcomeClassifier.isConcluded(outcome)) {
                concludedApproaches += count;
            } else {
                pendingApproaches += count;
            }
        }

        long actionsLoggedToday = actionRepository.countByDateGreaterThanEqual(startOfDay());

        return new QueueSummaryResponse(
                totalClients,
                actNow,
                lowCostAction,
                leaveAlone,
                highRiskNotApproached,
                clientsWithoutApproach,
                pendingApproaches,
                concludedApproaches,
                actionsLoggedToday
        );
    }

    public FocusNextClientResponse findNextInFocus(
            String queue,
            Integer afterPosition,
            boolean onlyUnapproached,
            int dailyGoal
    ) {
        int safeGoal = Math.max(dailyGoal, 1);

        QueueRepository.QueueRow row = queueRepository.findNextInFocus(queue, afterPosition, onlyUnapproached)
                .orElseThrow(() -> new NotFoundException(
                        "Next client in focus mode",
                        afterPosition != null ? "position > " + afterPosition : "empty queue"
                ));

        Score score = row.score();
        Client client = row.client();
        ScoreResponse scoreResponse = scoreMapper.toResponse(score);
        ActionCatalogResponse actionDetails = findCatalogEntry(scoreResponse.suggestedAction());

        String latestOutcome = actionRepository.findByCustomerIdOrderByDateDescIdDesc(score.getCustomerId())
                .stream()
                .findFirst()
                .map(Action::getOutcome)
                .orElse(null);

        long actionsToday = actionRepository.countByDateGreaterThanEqual(startOfDay());
        long remaining = queueRepository.countRemainingInFocus(queue, onlyUnapproached);

        return new FocusNextClientResponse(
                score.getCustomerId(),
                score.getScore(),
                score.getPosition(),
                score.getQueue(),
                score.getDominantFactor(),
                scoreResponse.factors(),
                score.getSuggestedAction(),
                actionDetails,
                client.getContract(),
                client.getInternetService(),
                client.getTenure(),
                client.getMonthlyCharges(),
                latestOutcome,
                actionsToday,
                safeGoal,
                remaining
        );
    }

    public ClientSheetResponse findClientSheet(String customerId) {
        Client client = clientRepository.findById(customerId)
                .orElseThrow(() -> new NotFoundException("Client", customerId));

        ClientResponse clientResponse = clientMapper.toResponse(client);

        ScoreResponse scoreResponse = scoreRepository.findById(customerId)
                .map(scoreMapper::toResponse)
                .orElse(null);

        ActionCatalogResponse actionDetails = scoreResponse != null
                ? findCatalogEntry(scoreResponse.suggestedAction())
                : null;

        List<ActionResponse> history = actionRepository.findByCustomerIdOrderByDateDescIdDesc(customerId)
                .stream()
                .map(actionMapper::toResponse)
                .toList();

        return new ClientSheetResponse(clientResponse, scoreResponse, actionDetails, history);
    }

    private ActionCatalogResponse findCatalogEntry(String suggestedAction) {
        if (suggestedAction == null || suggestedAction.isBlank()) {
            return null;
        }
        return actionCatalogRepository.findByActionIgnoreCase(suggestedAction)
                .map(actionCatalogMapper::toResponse)
                .orElse(null);
    }

    private OffsetDateTime startOfDay() {
        return LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toOffsetDateTime();
    }

    private Map<String, String> loadLatestOutcome(List<QueueRepository.QueueRow> rows) {
        if (rows.isEmpty()) {
            return Map.of();
        }
        List<String> customerIds = rows.stream()
                .map(r -> r.score().getCustomerId())
                .toList();

        Map<String, String> outcomes = new HashMap<>();
        for (Action action : actionRepository.findByCustomerIdInOrderByDateDescIdDesc(customerIds)) {
            outcomes.putIfAbsent(action.getCustomerId(), action.getOutcome());
        }
        return outcomes;
    }
}
