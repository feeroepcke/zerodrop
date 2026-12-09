package com.zerodrop.zerodrop.service;

import com.zerodrop.zerodrop.dto.response.ScoreQueueSummaryResponse;
import com.zerodrop.zerodrop.dto.response.ScoreResponse;
import com.zerodrop.zerodrop.dto.response.ScoreSummaryResponse;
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
    void findByCustomerIdShouldThrowNotFoundWhenMissing() {
        when(scoreRepository.findById("MISSING")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> scoreService.findByCustomerId("MISSING"))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("MISSING");
    }

    @Test
    @SuppressWarnings("unchecked")
    void findAllShouldOrderByPositionAscending() throws Exception {
        Score first = createScore("ZD-1", 1);
        when(scoreRepository.findAll(any(Specification.class), any(Sort.class))).thenReturn(List.of(first));

        List<ScoreResponse> result = scoreService.findAll("Agir agora", null, null, null, null);

        ArgumentCaptor<Sort> sortCaptor = ArgumentCaptor.forClass(Sort.class);
        verify(scoreRepository).findAll(any(Specification.class), sortCaptor.capture());

        Sort.Order order = sortCaptor.getValue().getOrderFor("position");
        assertThat(order).isNotNull();
        assertThat(order.getDirection()).isEqualTo(Sort.Direction.ASC);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).customerId()).isEqualTo("ZD-1");
    }

    @Test
    @SuppressWarnings("unchecked")
    void findQueueShouldPaginateOrderedByPositionAscending() throws Exception {
        Score first = createScore("ZD-1", 1);
        when(scoreRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(first)));

        Page<ScoreSummaryResponse> page = scoreService.findQueue(null, null, null, null, null, 0, 20);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(scoreRepository).findAll(any(Specification.class), pageableCaptor.capture());

        Sort.Order order = pageableCaptor.getValue().getSort().getOrderFor("position");
        assertThat(order).isNotNull();
        assertThat(order.getDirection()).isEqualTo(Sort.Direction.ASC);
        assertThat(page.getContent()).hasSize(1);
    }

    @Test
    void findNextInFocusShouldFetchNextByPositionAscending() throws Exception {
        Score next = createScore("ZD-2", 2);
        when(scoreRepository.findFirstByQueueIgnoreCaseAndPositionGreaterThanOrderByPositionAsc("Agir agora", 1))
                .thenReturn(Optional.of(next));

        ScoreResponse response = scoreService.findNextInFocus("Agir agora", 1);

        assertThat(response.customerId()).isEqualTo("ZD-2");
        assertThat(response.position()).isEqualTo(2);
    }

    @Test
    void getQueueSummaryShouldAggregateCounts() {
        when(scoreRepository.count()).thenReturn(100L);
        when(scoreRepository.countByQueueIgnoreCase(ScoreService.QUEUE_ACT_NOW)).thenReturn(20L);
        when(scoreRepository.countByQueueIgnoreCase(ScoreService.QUEUE_LOW_COST)).thenReturn(30L);
        when(scoreRepository.countByQueueIgnoreCase(ScoreService.QUEUE_LEAVE_ALONE)).thenReturn(50L);
        when(scoreRepository.countGroupBySuggestedAction()).thenReturn(List.<Object[]>of(
                new Object[]{"Ajuste de plano", 15L},
                new Object[]{"Mensagem automática", 30L}
        ));

        ScoreQueueSummaryResponse summary = scoreService.getQueueSummary();

        assertThat(summary.totalClients()).isEqualTo(100L);
        assertThat(summary.actNow()).isEqualTo(20L);
        assertThat(summary.lowCostAction()).isEqualTo(30L);
        assertThat(summary.leaveAlone()).isEqualTo(50L);
        assertThat(summary.bySuggestedAction())
                .containsEntry("Ajuste de plano", 15L)
                .containsEntry("Mensagem automática", 30L);
    }

    private Score createScore(String customerId, int position) throws Exception {
        Constructor<Score> ctor = Score.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        Score s = ctor.newInstance();
        ReflectionTestUtils.setField(s, "customerId", customerId);
        ReflectionTestUtils.setField(s, "score", new BigDecimal("0.88"));
        ReflectionTestUtils.setField(s, "position", position);
        ReflectionTestUtils.setField(s, "dominantFactor", "Contrato mensal (sem fidelidade)");
        ReflectionTestUtils.setField(s, "factors", "[{\"fator\":\"Contrato mensal (sem fidelidade)\",\"peso\":0.5}]");
        ReflectionTestUtils.setField(s, "suggestedAction", "Migração para contrato anual com desconto");
        ReflectionTestUtils.setField(s, "queue", "Agir agora");
        return s;
    }
}
