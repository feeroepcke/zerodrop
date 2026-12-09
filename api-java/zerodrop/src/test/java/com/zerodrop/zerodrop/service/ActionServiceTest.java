package com.zerodrop.zerodrop.service;

import com.zerodrop.zerodrop.dto.request.CreateActionRequest;
import com.zerodrop.zerodrop.dto.request.UpdateActionRequest;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Constructor;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ActionServiceTest {

    @Mock
    private ActionRepository actionRepository;
    @Mock
    private ActionCatalogRepository actionCatalogRepository;
    @Mock
    private ClientRepository clientRepository;

    private ActionService actionService;

    @BeforeEach
    void setUp() {
        actionService = new ActionService(
                actionRepository,
                actionCatalogRepository,
                clientRepository,
                new ActionMapper()
        );
    }

    @Test
    void createShouldValidateClientAndCatalogAndSaveAction() throws Exception {
        ActionCatalog catalog = createCatalog("Ajuste de plano");
        when(clientRepository.existsById("ZD-1042")).thenReturn(true);
        when(actionCatalogRepository.findByActionIgnoreCase("ajuste de plano")).thenReturn(Optional.of(catalog));
        when(actionRepository.save(any(Action.class))).thenAnswer(invocation -> {
            Action saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 10L);
            return saved;
        });

        CreateActionRequest request = new CreateActionRequest(
                "ZD-1042",
                "ajuste de plano",
                null,
                "Ana Oliveira",
                "In progress",
                "Customer asked for callback tomorrow"
        );

        ActionResponse response = actionService.create(request);

        ArgumentCaptor<Action> captor = ArgumentCaptor.forClass(Action.class);
        verify(actionRepository).save(captor.capture());

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.type()).isEqualTo("Ajuste de plano");
        assertThat(response.date()).isNotNull();
        assertThat(response.owner()).isEqualTo("Ana Oliveira");
        assertThat(response.outcome()).isEqualTo("In progress");
        assertThat(captor.getValue().getType()).isEqualTo("Ajuste de plano");
    }

    @Test
    void createShouldThrowNotFoundWhenClientDoesNotExist() {
        when(clientRepository.existsById("MISSING")).thenReturn(false);

        CreateActionRequest request = new CreateActionRequest(
                "MISSING", "Ajuste de plano", null, "Ana", "Pending", null
        );

        assertThatThrownBy(() -> actionService.create(request))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void createShouldThrowIllegalArgumentWhenTypeIsNotInCatalog() {
        when(clientRepository.existsById("ZD-1042")).thenReturn(true);
        when(actionCatalogRepository.findByActionIgnoreCase("Unknown action")).thenReturn(Optional.empty());

        CreateActionRequest request = new CreateActionRequest(
                "ZD-1042", "Unknown action", null, "Ana", "Pending", null
        );

        assertThatThrownBy(() -> actionService.create(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid action type");
    }

    @Test
    void updateShouldModifyOutcomeAndNotes() {
        Action existing = new Action(
                "ZD-1042",
                "Ajuste de plano",
                OffsetDateTime.now(),
                "Ana Oliveira",
                "In progress",
                "First contact"
        );
        ReflectionTestUtils.setField(existing, "id", 1L);

        when(actionRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(actionRepository.save(any(Action.class))).thenAnswer(inv -> inv.getArgument(0));

        ActionResponse updated = actionService.update(1L, new UpdateActionRequest("Retained", "Accepted new plan"));

        assertThat(updated.outcome()).isEqualTo("Retained");
        assertThat(updated.notes()).isEqualTo("Accepted new plan");
    }

    @Test
    void getEffectivenessShouldCalculateRetentionRatePreservedRevenueAndByType() throws Exception {
        ActionCatalog planAdjustment = createCatalog("Ajuste de plano");
        ActionCatalog techSupport = createCatalog("Oferta de suporte técnico por 3 meses");
        ActionCatalog autoMessage = createCatalog("Mensagem automática");

        OffsetDateTime now = OffsetDateTime.now();
        List<Action> actions = List.of(
                new Action("C-1", "Oferta de suporte técnico por 3 meses", now, "Ana", "Retido", null),
                new Action("C-2", "Ajuste de plano", now, "Ana", "Retained", null),
                new Action("C-2", "Ajuste de plano", now.minusDays(1), "Ana", "Retido", null),
                new Action("C-3", "Ajuste de plano", now, "Ana", "Cancelou", null),
                new Action("C-4", "Ajuste de plano", now, "Ana", "Em andamento", null),
                new Action("C-5", "Mensagem automática", now, "Ana", "Pendente", null)
        );

        Client c1 = createClient("C-1", "150.00");
        Client c2 = createClient("C-2", "200.50");

        when(actionRepository.findAll()).thenReturn(actions);
        when(actionCatalogRepository.findAllByOrderByActionAsc()).thenReturn(List.of(planAdjustment, autoMessage, techSupport));
        when(clientRepository.findAllById(Set.of("C-1", "C-2"))).thenReturn(List.of(c1, c2));

        ActionEffectivenessResponse resp = actionService.getEffectiveness();

        assertThat(resp.totalActions()).isEqualTo(6);
        assertThat(resp.totalConcluded()).isEqualTo(4);
        assertThat(resp.totalRetained()).isEqualTo(3);
        assertThat(resp.retentionRate()).isEqualByComparingTo("0.7500");
        assertThat(resp.retentionRatePercent()).isEqualByComparingTo("75.00");
        assertThat(resp.preservedRevenue()).isEqualByComparingTo("350.50");

        assertThat(resp.byActionType()).hasSize(3);
        assertThat(resp.byActionType().get(0).type()).isEqualTo("Oferta de suporte técnico por 3 meses");
        assertThat(resp.byActionType().get(0).successRatePercent()).isEqualByComparingTo("100.00");
        assertThat(resp.byActionType().get(1).type()).isEqualTo("Ajuste de plano");
        assertThat(resp.byActionType().get(1).successRatePercent()).isEqualByComparingTo("66.67");
        assertThat(resp.byActionType().get(2).type()).isEqualTo("Mensagem automática");
        assertThat(resp.byActionType().get(2).successRate()).isNull();
        assertThat(resp.byActionType().get(2).successRatePercent()).isNull();
    }

    @Test
    void getEffectivenessWithNoActionsShouldReturnZerosAndCatalogWithoutResults() throws Exception {
        ActionCatalog planAdjustment = createCatalog("Ajuste de plano");
        when(actionRepository.findAll()).thenReturn(List.of());
        when(actionCatalogRepository.findAllByOrderByActionAsc()).thenReturn(List.of(planAdjustment));

        ActionEffectivenessResponse resp = actionService.getEffectiveness();

        assertThat(resp.totalActions()).isZero();
        assertThat(resp.totalConcluded()).isZero();
        assertThat(resp.totalRetained()).isZero();
        assertThat(resp.retentionRate()).isNull();
        assertThat(resp.retentionRatePercent()).isNull();
        assertThat(resp.preservedRevenue()).isEqualByComparingTo("0.00");
        assertThat(resp.byActionType()).hasSize(1);
        assertThat(resp.byActionType().get(0).successRate()).isNull();
    }

    private Client createClient(String customerId, String monthlyCharges) {
        Client c = new Client();
        ReflectionTestUtils.setField(c, "customerId", customerId);
        ReflectionTestUtils.setField(c, "monthlyCharges", new BigDecimal(monthlyCharges));
        return c;
    }

    private ActionCatalog createCatalog(String action) throws Exception {
        Constructor<ActionCatalog> ctor = ActionCatalog.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        ActionCatalog c = ctor.newInstance();
        ReflectionTestUtils.setField(c, "action", action);
        return c;
    }
}
