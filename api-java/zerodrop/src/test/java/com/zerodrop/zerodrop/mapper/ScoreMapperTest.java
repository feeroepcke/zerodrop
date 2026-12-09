package com.zerodrop.zerodrop.mapper;

import com.zerodrop.zerodrop.dto.response.ScoreResponse;
import com.zerodrop.zerodrop.dto.response.ScoreSummaryResponse;
import com.zerodrop.zerodrop.model.Score;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import tools.jackson.databind.json.JsonMapper;

import java.lang.reflect.Constructor;
import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ScoreMapperTest {

    private ScoreMapper scoreMapper;

    @BeforeEach
    void setUp() {
        scoreMapper = new ScoreMapper(JsonMapper.builder().build());
    }

    @Test
    void toResponseShouldMapFieldsAndParseDatabaseFactorsJson() throws Exception {
        Score score = createScore(
                "ZD-1042",
                new BigDecimal("0.94"),
                1,
                "Contrato mensal (sem fidelidade)",
                """
                [
                  {"fator": "Contrato mensal (sem fidelidade)", "peso": 0.52},
                  {"fator": "Sem suporte técnico", "peso": 0.31},
                  {"fator": "Fatura eletrônica", "peso": 0.17}
                ]
                """,
                "Migração para contrato anual com desconto",
                "Agir agora"
        );

        ScoreResponse response = scoreMapper.toResponse(score);

        assertThat(response.customerId()).isEqualTo("ZD-1042");
        assertThat(response.score()).isEqualByComparingTo("0.94");
        assertThat(response.position()).isEqualTo(1);
        assertThat(response.dominantFactor()).isEqualTo("Contrato mensal (sem fidelidade)");
        assertThat(response.suggestedAction()).isEqualTo("Migração para contrato anual com desconto");
        assertThat(response.queue()).isEqualTo("Agir agora");
        assertThat(response.factors()).hasSize(3);
        assertThat(response.factors().get(0).factor()).isEqualTo("Contrato mensal (sem fidelidade)");
        assertThat(response.factors().get(0).weight()).isEqualByComparingTo("0.52");
        assertThat(response.annualMargin()).isEqualByComparingTo("1200.50");
        assertThat(response.revenueAtRisk()).isEqualByComparingTo("1128.47");
        assertThat(response.expectedProfit()).isEqualByComparingTo("450.00");
        assertThat(response.revenuePosition()).isEqualTo(5);
    }

    @Test
    void toResponseShouldReturnEmptyListWhenFactorsAreNullOrInvalid() throws Exception {
        Score withoutFactors = createScore("ZD-1043", new BigDecimal("0.50"), 2, "Reason", null, "Ajuste de plano", "Ação barata");
        Score invalidJson = createScore("ZD-1044", new BigDecimal("0.20"), 3, "Reason", "{invalid-json", "Nenhuma (monitorar)", "Deixar quieto");

        assertThat(scoreMapper.toResponse(withoutFactors).factors()).isEmpty();
        assertThat(scoreMapper.toResponse(invalidJson).factors()).isEmpty();
    }

    @Test
    void toSummaryShouldMapMainQueueFields() throws Exception {
        Score score = createScore("ZD-1042", new BigDecimal("0.94"), 1, "Contrato mensal (sem fidelidade)", "[]", "Ajuste de plano", "Agir agora");

        ScoreSummaryResponse summary = scoreMapper.toSummary(score);

        assertThat(summary.customerId()).isEqualTo("ZD-1042");
        assertThat(summary.score()).isEqualByComparingTo("0.94");
        assertThat(summary.position()).isEqualTo(1);
        assertThat(summary.dominantFactor()).isEqualTo("Contrato mensal (sem fidelidade)");
        assertThat(summary.suggestedAction()).isEqualTo("Ajuste de plano");
        assertThat(summary.queue()).isEqualTo("Agir agora");
    }

    private Score createScore(
            String customerId,
            BigDecimal scoreValue,
            Integer position,
            String dominantFactor,
            String factors,
            String suggestedAction,
            String queue
    ) throws Exception {
        Constructor<Score> ctor = Score.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        Score s = ctor.newInstance();
        ReflectionTestUtils.setField(s, "customerId", customerId);
        ReflectionTestUtils.setField(s, "score", scoreValue);
        ReflectionTestUtils.setField(s, "position", position);
        ReflectionTestUtils.setField(s, "dominantFactor", dominantFactor);
        ReflectionTestUtils.setField(s, "factors", factors);
        ReflectionTestUtils.setField(s, "suggestedAction", suggestedAction);
        ReflectionTestUtils.setField(s, "queue", queue);
        ReflectionTestUtils.setField(s, "annualMargin", new BigDecimal("1200.50"));
        ReflectionTestUtils.setField(s, "revenueAtRisk", new BigDecimal("1128.47"));
        ReflectionTestUtils.setField(s, "expectedProfit", new BigDecimal("450.00"));
        ReflectionTestUtils.setField(s, "revenuePosition", 5);
        return s;
    }
}
