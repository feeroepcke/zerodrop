package com.zerodrop.zerodrop.service;

import com.zerodrop.zerodrop.dto.response.ScoreQueueSummaryResponse;
import com.zerodrop.zerodrop.dto.response.ScoreResponse;
import com.zerodrop.zerodrop.dto.response.ScoreResumeResponse;
import com.zerodrop.zerodrop.exception.NotFoundException;
import com.zerodrop.zerodrop.mapper.ScoreMapper;
import com.zerodrop.zerodrop.model.Score;
import com.zerodrop.zerodrop.repository.ScoreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.util.ReflectionTestUtils;
import tools.jackson.databind.json.JsonMapper;

import java.lang.reflect.Constructor;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ScoreServiceTest {

    @Mock
    private ScoreRepository scoreRepository;

    private ScoreService scoreService;

    @BeforeEach
    void setUp() {
        ScoreMapper mapper = new ScoreMapper(JsonMapper.builder().build());
        scoreService = new ScoreService(scoreRepository, mapper);
    }

    @Test
    void findByCustomerIdDeveLancarNotFoundQuandoNaoExistir() {
        when(scoreRepository.findById("INEXISTENTE")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> scoreService.findByCustomerId("INEXISTENTE"))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("INEXISTENTE");
    }

    @Test
    @SuppressWarnings("unchecked")
    void findAllDeveOrdenarPorPosicaoCrescente() throws Exception {
        Score first = createScore("ZD-1", 1);
        when(scoreRepository.findAll(any(Specification.class), any(Sort.class))).thenReturn(List.of(first));

        List<ScoreResponse> result = scoreService.findAll("Agir agora", null, null, null, null);

        ArgumentCaptor<Sort> sortCaptor = ArgumentCaptor.forClass(Sort.class);
        verify(scoreRepository).findAll(any(Specification.class), sortCaptor.capture());

        Sort.Order order = sortCaptor.getValue().getOrderFor("posicao");
        assertThat(order).isNotNull();
        assertThat(order.getDirection()).isEqualTo(Sort.Direction.ASC);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).customerId()).isEqualTo("ZD-1");
    }

    @Test
    @SuppressWarnings("unchecked")
    void findFilaDevePaginarOrdenadoPorPosicaoCrescente() throws Exception {
        Score first = createScore("ZD-1", 1);
        when(scoreRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(first)));

        Page<ScoreResumeResponse> page = scoreService.findFila(null, null, null, null, null, 0, 20);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(scoreRepository).findAll(any(Specification.class), pageableCaptor.capture());

        Sort.Order order = pageableCaptor.getValue().getSort().getOrderFor("posicao");
        assertThat(order).isNotNull();
        assertThat(order.getDirection()).isEqualTo(Sort.Direction.ASC);
        assertThat(page.getContent()).hasSize(1);
    }

    @Test
    void findNextInFocusDeveBuscarProximoPorPosicaoCrescente() throws Exception {
        Score next = createScore("ZD-2", 2);
        when(scoreRepository.findFirstByFilaIgnoreCaseAndPosicaoGreaterThanOrderByPosicaoAsc("Agir agora", 1))
                .thenReturn(Optional.of(next));

        ScoreResponse response = scoreService.findNextInFocus("Agir agora", 1);

        assertThat(response.customerId()).isEqualTo("ZD-2");
        assertThat(response.posicao()).isEqualTo(2);
    }

    @Test
    void getResumoFilaDeveConsolidarContagens() {
        when(scoreRepository.count()).thenReturn(100L);
        when(scoreRepository.countByFilaIgnoreCase(ScoreService.FILA_AGIR_AGORA)).thenReturn(20L);
        when(scoreRepository.countByFilaIgnoreCase(ScoreService.FILA_ACAO_BARATA)).thenReturn(30L);
        when(scoreRepository.countByFilaIgnoreCase(ScoreService.FILA_DEIXAR_QUIETO)).thenReturn(50L);
        when(scoreRepository.countGroupByAcaoSugerida()).thenReturn(List.<Object[]>of(
                new Object[]{"Ajuste de plano", 15L},
                new Object[]{"Mensagem automática", 30L}
        ));

        ScoreQueueSummaryResponse resumo = scoreService.getResumoFila();

        assertThat(resumo.totalClientes()).isEqualTo(100L);
        assertThat(resumo.agirAgora()).isEqualTo(20L);
        assertThat(resumo.acaoBarata()).isEqualTo(30L);
        assertThat(resumo.deixarQuieto()).isEqualTo(50L);
        assertThat(resumo.porAcaoSugerida())
                .containsEntry("Ajuste de plano", 15L)
                .containsEntry("Mensagem automática", 30L);
    }

    private Score createScore(String customerId, int posicao) throws Exception {
        Constructor<Score> ctor = Score.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        Score s = ctor.newInstance();
        ReflectionTestUtils.setField(s, "customerId", customerId);
        ReflectionTestUtils.setField(s, "score", new BigDecimal("0.88"));
        ReflectionTestUtils.setField(s, "posicao", posicao);
        ReflectionTestUtils.setField(s, "fatorDominante", "Contrato mensal (sem fidelidade)");
        ReflectionTestUtils.setField(s, "fatores", "[{\"fator\":\"Contrato mensal (sem fidelidade)\",\"peso\":0.5}]");
        ReflectionTestUtils.setField(s, "acaoSugerida", "Migração para contrato anual com desconto");
        ReflectionTestUtils.setField(s, "fila", "Agir agora");
        return s;
    }
}
