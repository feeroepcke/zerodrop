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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Constructor;
import java.time.OffsetDateTime;
import java.util.Optional;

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
    void createDeveValidarClienteECatalogoEGravarAcao() throws Exception {
        ActionCatalog catalog = createCatalog("Ajuste de plano");
        when(clientRepository.existsById("ZD-1042")).thenReturn(true);
        when(actionCatalogRepository.findByAcaoIgnoreCase("ajuste de plano")).thenReturn(Optional.of(catalog));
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
                "Em andamento",
                "Cliente pediu retorno amanhã"
        );

        ActionResponse response = actionService.create(request);

        ArgumentCaptor<Action> captor = ArgumentCaptor.forClass(Action.class);
        verify(actionRepository).save(captor.capture());

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.tipo()).isEqualTo("Ajuste de plano");
        assertThat(response.data()).isNotNull();
        assertThat(response.responsavel()).isEqualTo("Ana Oliveira");
        assertThat(response.resultado()).isEqualTo("Em andamento");
        assertThat(captor.getValue().getTipo()).isEqualTo("Ajuste de plano");
    }

    @Test
    void createDeveLancarNotFoundSeClienteNaoExistir() {
        when(clientRepository.existsById("INEXISTENTE")).thenReturn(false);

        CreateActionRequest request = new CreateActionRequest(
                "INEXISTENTE", "Ajuste de plano", null, "Ana", "Pendente", null
        );

        assertThatThrownBy(() -> actionService.create(request))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void createDeveLancarIllegalArgumentSeTipoNaoEstiverNoCatalogo() {
        when(clientRepository.existsById("ZD-1042")).thenReturn(true);
        when(actionCatalogRepository.findByAcaoIgnoreCase("Acao inventada")).thenReturn(Optional.empty());

        CreateActionRequest request = new CreateActionRequest(
                "ZD-1042", "Acao inventada", null, "Ana", "Pendente", null
        );

        assertThatThrownBy(() -> actionService.create(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Tipo de ação inválido");
    }

    @Test
    void updateDeveAtualizarResultadoEObservacao() {
        Action existing = new Action(
                "ZD-1042",
                "Ajuste de plano",
                OffsetDateTime.now(),
                "Ana Oliveira",
                "Em andamento",
                "Primeiro contato"
        );
        ReflectionTestUtils.setField(existing, "id", 1L);

        when(actionRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(actionRepository.save(any(Action.class))).thenAnswer(inv -> inv.getArgument(0));

        ActionResponse updated = actionService.update(1L, new UpdateActionRequest("Retido", "Aceitou o novo plano"));

        assertThat(updated.resultado()).isEqualTo("Retido");
        assertThat(updated.observacao()).isEqualTo("Aceitou o novo plano");
    }

    private ActionCatalog createCatalog(String acao) throws Exception {
        Constructor<ActionCatalog> ctor = ActionCatalog.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        ActionCatalog c = ctor.newInstance();
        ReflectionTestUtils.setField(c, "acao", acao);
        return c;
    }
}
