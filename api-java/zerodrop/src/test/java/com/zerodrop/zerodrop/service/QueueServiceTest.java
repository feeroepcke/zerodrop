package com.zerodrop.zerodrop.service;

import com.zerodrop.zerodrop.dto.response.ClientSheetResponse;
import com.zerodrop.zerodrop.dto.response.FocusNextClientResponse;
import com.zerodrop.zerodrop.dto.response.QueueItemResponse;
import com.zerodrop.zerodrop.dto.response.QueueSummaryResponse;
import com.zerodrop.zerodrop.exception.NotFoundException;
import com.zerodrop.zerodrop.mapper.ActionCatalogMapper;
import com.zerodrop.zerodrop.mapper.ActionMapper;
import com.zerodrop.zerodrop.mapper.ClientMapper;
import com.zerodrop.zerodrop.mapper.ScoreMapper;
import com.zerodrop.zerodrop.model.Action;
import com.zerodrop.zerodrop.model.ActionCatalog;
import com.zerodrop.zerodrop.model.Client;
import com.zerodrop.zerodrop.model.Score;
import com.zerodrop.zerodrop.repository.ActionCatalogRepository;
import com.zerodrop.zerodrop.repository.ActionRepository;
import com.zerodrop.zerodrop.repository.ClientRepository;
import com.zerodrop.zerodrop.repository.QueueRepository;
import com.zerodrop.zerodrop.repository.ScoreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;
import tools.jackson.databind.json.JsonMapper;

import java.lang.reflect.Constructor;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QueueServiceTest {

    @Mock
    private QueueRepository queueRepository;
    @Mock
    private ClientRepository clientRepository;
    @Mock
    private ScoreRepository scoreRepository;
    @Mock
    private ActionRepository actionRepository;
    @Mock
    private ActionCatalogRepository actionCatalogRepository;

    private QueueService queueService;

    @BeforeEach
    void setUp() {
        queueService = new QueueService(
                queueRepository,
                clientRepository,
                scoreRepository,
                actionRepository,
                actionCatalogRepository,
                new ClientMapper(),
                new ScoreMapper(JsonMapper.builder().build()),
                new ActionMapper(),
                new ActionCatalogMapper()
        );
    }

    @Test
    void findQueueShouldCombineScoreClientAndLatestActionOutcome() throws Exception {
        Score score = createScore("ZD-1042", 1, "0.94", "Ajuste de plano");
        Client client = createClient("ZD-1042", "Month-to-month", "Fiber optic", 3, "189.90");
        Action latestAction = new Action("ZD-1042", "Ajuste de plano", OffsetDateTime.now(), "Ana", "In progress", null);
        Action olderAction = new Action("ZD-1042", "Mensagem automática", OffsetDateTime.now().minusDays(2), "Ana", "No answer", null);

        when(queueRepository.findQueue(
                eq("Agir agora"), eq(null), eq("Month-to-month"), eq(null), eq("In progress"), eq(null),
                eq(new BigDecimal("0.7")), eq(new BigDecimal("1.0")), any(Pageable.class)
        )).thenReturn(new PageImpl<>(List.of(new QueueRepository.QueueRow(score, client))));

        when(actionRepository.findByCustomerIdInOrderByDateDescIdDesc(List.of("ZD-1042")))
                .thenReturn(List.of(latestAction, olderAction));

        Page<QueueItemResponse> page = queueService.findQueue(
                "Agir agora", null, "Month-to-month", null, "In progress", null,
                new BigDecimal("0.7"), new BigDecimal("1.0"), 0, 20
        );

        assertThat(page.getContent()).hasSize(1);
        QueueItemResponse item = page.getContent().get(0);
        assertThat(item.customerId()).isEqualTo("ZD-1042");
        assertThat(item.position()).isEqualTo(1);
        assertThat(item.contract()).isEqualTo("Month-to-month");
        assertThat(item.internetService()).isEqualTo("Fiber optic");
        assertThat(item.monthlyCharges()).isEqualByComparingTo("189.90");
        assertThat(item.latestActionOutcome()).isEqualTo("In progress");
    }

    @Test
    void getSummaryShouldCombineScoreAndActionCounts() {
        when(scoreRepository.count()).thenReturn(24L);
        when(scoreRepository.countByQueueIgnoreCase(ScoreService.QUEUE_ACT_NOW)).thenReturn(6L);
        when(scoreRepository.countByQueueIgnoreCase(ScoreService.QUEUE_LOW_COST)).thenReturn(8L);
        when(scoreRepository.countByQueueIgnoreCase(ScoreService.QUEUE_LEAVE_ALONE)).thenReturn(10L);
        when(scoreRepository.countByQueueWithoutActions(ScoreService.QUEUE_ACT_NOW)).thenReturn(5L);
        when(scoreRepository.countWithoutActions()).thenReturn(12L);
        when(actionRepository.countGroupByOutcome()).thenReturn(List.<Object[]>of(
                new Object[]{"Retained", 7L},
                new Object[]{"Cancelou", 2L},
                new Object[]{"In progress", 3L},
                new Object[]{"Pending", 1L}
        ));
        when(actionRepository.countByDateGreaterThanEqual(any(OffsetDateTime.class))).thenReturn(4L);

        QueueSummaryResponse summary = queueService.getSummary();

        assertThat(summary.totalClients()).isEqualTo(24L);
        assertThat(summary.actNow()).isEqualTo(6L);
        assertThat(summary.lowCostAction()).isEqualTo(8L);
        assertThat(summary.leaveAlone()).isEqualTo(10L);
        assertThat(summary.highRiskNotApproached()).isEqualTo(5L);
        assertThat(summary.clientsWithoutApproach()).isEqualTo(12L);
        assertThat(summary.pendingApproaches()).isEqualTo(4L);
        assertThat(summary.concludedApproaches()).isEqualTo(9L);
        assertThat(summary.actionsLoggedToday()).isEqualTo(4L);
    }

    @Test
    void findNextInFocusShouldReturnFullClientDetailsAndDailyProgress() throws Exception {
        Score score = createScore("ZD-1042", 1, "0.94", "Ajuste de plano");
        Client client = createClient("ZD-1042", "Month-to-month", "Fiber optic", 3, "189.90");
        ActionCatalog catalog = createCatalog("Ajuste de plano", "6.00", "80.00", "0.15");

        when(queueRepository.findNextInFocus("Agir agora", null, true))
                .thenReturn(Optional.of(new QueueRepository.QueueRow(score, client)));
        when(actionCatalogRepository.findByActionIgnoreCase("Ajuste de plano")).thenReturn(Optional.of(catalog));
        when(actionRepository.findByCustomerIdOrderByDateDescIdDesc("ZD-1042")).thenReturn(List.of());
        when(actionRepository.countByDateGreaterThanEqual(any(OffsetDateTime.class))).thenReturn(1L);
        when(queueRepository.countRemainingInFocus("Agir agora", true)).thenReturn(5L);

        FocusNextClientResponse focus = queueService.findNextInFocus("Agir agora", null, true, 15);

        assertThat(focus.customerId()).isEqualTo("ZD-1042");
        assertThat(focus.position()).isEqualTo(1);
        assertThat(focus.internetService()).isEqualTo("Fiber optic");
        assertThat(focus.monthlyCharges()).isEqualByComparingTo("189.90");
        assertThat(focus.factors()).hasSize(1);
        assertThat(focus.suggestedActionDetails().totalCost()).isEqualByComparingTo("86.00");
        assertThat(focus.latestActionOutcome()).isNull();
        assertThat(focus.actionsLoggedToday()).isEqualTo(1L);
        assertThat(focus.dailyGoal()).isEqualTo(15);
        assertThat(focus.remainingInQueue()).isEqualTo(5L);
    }

    @Test
    void findNextInFocusShouldThrowNotFoundWhenQueueIsEmpty() {
        when(queueRepository.findNextInFocus(null, 10, true)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> queueService.findNextInFocus(null, 10, true, 15))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void findClientSheetShouldConsolidateClientScoreFactorsCatalogAndHistory() throws Exception {
        Client client = createClient("ZD-1042", "Month-to-month", "Fiber optic", 3, "189.90");
        Score score = createScore("ZD-1042", 1, "0.94", "Ajuste de plano");
        ActionCatalog catalog = createCatalog("Ajuste de plano", "10.00", "25.00", "0.35");
        Action action = new Action("ZD-1042", "Ajuste de plano", OffsetDateTime.now(), "Ana", "Retained", "Plan adjusted");
        ReflectionTestUtils.setField(action, "id", 5L);

        when(clientRepository.findById("ZD-1042")).thenReturn(Optional.of(client));
        when(scoreRepository.findById("ZD-1042")).thenReturn(Optional.of(score));
        when(actionCatalogRepository.findByActionIgnoreCase("Ajuste de plano")).thenReturn(Optional.of(catalog));
        when(actionRepository.findByCustomerIdOrderByDateDescIdDesc("ZD-1042")).thenReturn(List.of(action));

        ClientSheetResponse sheet = queueService.findClientSheet("ZD-1042");

        assertThat(sheet.client().customerId()).isEqualTo("ZD-1042");
        assertThat(sheet.score().position()).isEqualTo(1);
        assertThat(sheet.score().factors()).hasSize(1);
        assertThat(sheet.suggestedActionDetails().totalCost()).isEqualByComparingTo("35.00");
        assertThat(sheet.actionHistory()).hasSize(1);
        assertThat(sheet.actionHistory().get(0).outcome()).isEqualTo("Retained");
    }

    @Test
    void findClientSheetShouldThrowNotFoundWhenClientDoesNotExist() {
        when(clientRepository.findById("MISSING")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> queueService.findClientSheet("MISSING"))
                .isInstanceOf(NotFoundException.class);
    }

    private Client createClient(String id, String contract, String internet, int tenure, String monthly) {
        Client c = new Client();
        ReflectionTestUtils.setField(c, "customerId", id);
        ReflectionTestUtils.setField(c, "contract", contract);
        ReflectionTestUtils.setField(c, "internetService", internet);
        ReflectionTestUtils.setField(c, "tenure", tenure);
        ReflectionTestUtils.setField(c, "monthlyCharges", new BigDecimal(monthly));
        return c;
    }

    private Score createScore(String id, int position, String scoreVal, String suggestedAction) throws Exception {
        Constructor<Score> ctor = Score.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        Score s = ctor.newInstance();
        ReflectionTestUtils.setField(s, "customerId", id);
        ReflectionTestUtils.setField(s, "position", position);
        ReflectionTestUtils.setField(s, "score", new BigDecimal(scoreVal));
        ReflectionTestUtils.setField(s, "dominantFactor", "Contrato mensal (sem fidelidade)");
        ReflectionTestUtils.setField(s, "factors", "[{\"fator\":\"Contrato mensal (sem fidelidade)\",\"peso\":0.5}]");
        ReflectionTestUtils.setField(s, "suggestedAction", suggestedAction);
        ReflectionTestUtils.setField(s, "queue", "Agir agora");
        return s;
    }

    private ActionCatalog createCatalog(String action, String contactCost, String offerCost, String saveRate) throws Exception {
        Constructor<ActionCatalog> ctor = ActionCatalog.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        ActionCatalog c = ctor.newInstance();
        ReflectionTestUtils.setField(c, "action", action);
        ReflectionTestUtils.setField(c, "contactCost", new BigDecimal(contactCost));
        ReflectionTestUtils.setField(c, "offerCost", new BigDecimal(offerCost));
        ReflectionTestUtils.setField(c, "saveRate", new BigDecimal(saveRate));
        return c;
    }
}
