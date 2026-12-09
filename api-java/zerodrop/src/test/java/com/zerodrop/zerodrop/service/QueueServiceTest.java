package com.zerodrop.zerodrop.service;

import com.zerodrop.zerodrop.dto.response.ClientSheetResponse;
import com.zerodrop.zerodrop.dto.response.QueueItemResponse;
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
    void findFilaDeveCombinarScoreClienteEUltimoResultadoDeAcao() throws Exception {
        Score score = createScore("ZD-1042", 1, "0.94", "Ajuste de plano");
        Client client = createClient("ZD-1042", "Month-to-month", "Fiber optic", 3, "189.90");
        Action latestAction = new Action("ZD-1042", "Ajuste de plano", OffsetDateTime.now(), "Ana", "Em andamento", null);
        Action olderAction = new Action("ZD-1042", "Mensagem automática", OffsetDateTime.now().minusDays(2), "Ana", "Sem resposta", null);

        when(queueRepository.findQueue(
                eq("Agir agora"), eq(null), eq("Month-to-month"), eq(null), eq(null),
                eq(new BigDecimal("0.7")), eq(new BigDecimal("1.0")), any(Pageable.class)
        )).thenReturn(new PageImpl<>(List.of(new QueueRepository.QueueRow(score, client))));

        when(actionRepository.findByCustomerIdInOrderByDataDescIdDesc(List.of("ZD-1042")))
                .thenReturn(List.of(latestAction, olderAction));

        Page<QueueItemResponse> page = queueService.findFila(
                "Agir agora", null, "Month-to-month", null, null,
                new BigDecimal("0.7"), new BigDecimal("1.0"), 0, 20
        );

        assertThat(page.getContent()).hasSize(1);
        QueueItemResponse item = page.getContent().get(0);
        assertThat(item.customerId()).isEqualTo("ZD-1042");
        assertThat(item.posicao()).isEqualTo(1);
        assertThat(item.contract()).isEqualTo("Month-to-month");
        assertThat(item.internetService()).isEqualTo("Fiber optic");
        assertThat(item.monthlyCharges()).isEqualByComparingTo("189.90");
        assertThat(item.ultimoResultadoAcao()).isEqualTo("Em andamento");
    }

    @Test
    void findFichaDeveConsolidarClienteScoreFatoresCatalogoEHistorico() throws Exception {
        Client client = createClient("ZD-1042", "Month-to-month", "Fiber optic", 3, "189.90");
        Score score = createScore("ZD-1042", 1, "0.94", "Ajuste de plano");
        ActionCatalog catalog = createCatalog("Ajuste de plano", "10.00", "25.00", "0.35");
        Action action = new Action("ZD-1042", "Ajuste de plano", OffsetDateTime.now(), "Ana", "Retido", "Plano ajustado");
        ReflectionTestUtils.setField(action, "id", 5L);

        when(clientRepository.findById("ZD-1042")).thenReturn(Optional.of(client));
        when(scoreRepository.findById("ZD-1042")).thenReturn(Optional.of(score));
        when(actionCatalogRepository.findByAcaoIgnoreCase("Ajuste de plano")).thenReturn(Optional.of(catalog));
        when(actionRepository.findByCustomerIdOrderByDataDescIdDesc("ZD-1042")).thenReturn(List.of(action));

        ClientSheetResponse ficha = queueService.findFicha("ZD-1042");

        assertThat(ficha.cliente().customerId()).isEqualTo("ZD-1042");
        assertThat(ficha.score().posicao()).isEqualTo(1);
        assertThat(ficha.score().fatores()).hasSize(1);
        assertThat(ficha.acaoSugeridaDetalhes().custoTotal()).isEqualByComparingTo("35.00");
        assertThat(ficha.historicoAcoes()).hasSize(1);
        assertThat(ficha.historicoAcoes().get(0).resultado()).isEqualTo("Retido");
    }

    @Test
    void findFichaDeveLancarNotFoundQuandoClienteNaoExistir() {
        when(clientRepository.findById("NAO-EXISTE")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> queueService.findFicha("NAO-EXISTE"))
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

    private Score createScore(String id, int posicao, String scoreVal, String acaoSugerida) throws Exception {
        Constructor<Score> ctor = Score.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        Score s = ctor.newInstance();
        ReflectionTestUtils.setField(s, "customerId", id);
        ReflectionTestUtils.setField(s, "posicao", posicao);
        ReflectionTestUtils.setField(s, "score", new BigDecimal(scoreVal));
        ReflectionTestUtils.setField(s, "fatorDominante", "Contrato mensal (sem fidelidade)");
        ReflectionTestUtils.setField(s, "fatores", "[{\"fator\":\"Contrato mensal (sem fidelidade)\",\"peso\":0.5}]");
        ReflectionTestUtils.setField(s, "acaoSugerida", acaoSugerida);
        ReflectionTestUtils.setField(s, "fila", "Agir agora");
        return s;
    }

    private ActionCatalog createCatalog(String acao, String contato, String oferta, String taxa) throws Exception {
        Constructor<ActionCatalog> ctor = ActionCatalog.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        ActionCatalog c = ctor.newInstance();
        ReflectionTestUtils.setField(c, "acao", acao);
        ReflectionTestUtils.setField(c, "custoContato", new BigDecimal(contato));
        ReflectionTestUtils.setField(c, "custoOferta", new BigDecimal(oferta));
        ReflectionTestUtils.setField(c, "taxaSalvamento", new BigDecimal(taxa));
        return c;
    }
}
