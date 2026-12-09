package com.zerodrop.zerodrop.mapper;

import com.zerodrop.zerodrop.dto.response.ScoreResponse;
import com.zerodrop.zerodrop.dto.response.ScoreResumeResponse;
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
    void toResponseDeveConverterCamposEFatoresJson() throws Exception {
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
        assertThat(response.posicao()).isEqualTo(1);
        assertThat(response.fatorDominante()).isEqualTo("Contrato mensal (sem fidelidade)");
        assertThat(response.acaoSugerida()).isEqualTo("Migração para contrato anual com desconto");
        assertThat(response.fila()).isEqualTo("Agir agora");
        assertThat(response.fatores()).hasSize(3);
        assertThat(response.fatores().get(0).fator()).isEqualTo("Contrato mensal (sem fidelidade)");
        assertThat(response.fatores().get(0).peso()).isEqualByComparingTo("0.52");
        assertThat(response.margemAnual()).isEqualByComparingTo("1200.50");
        assertThat(response.receitaRisco()).isEqualByComparingTo("1128.47");
        assertThat(response.lucroEsperado()).isEqualByComparingTo("450.00");
        assertThat(response.posicaoReceita()).isEqualTo(5);
    }

    @Test
    void toResponseDeveRetornarListaVaziaQuandoFatoresForNuloOuInvalido() throws Exception {
        Score semFatores = createScore("ZD-1043", new BigDecimal("0.50"), 2, "Motivo", null, "Ajuste de plano", "Ação barata");
        Score jsonInvalido = createScore("ZD-1044", new BigDecimal("0.20"), 3, "Motivo", "{json-invalido", "Nenhuma (monitorar)", "Deixar quieto");

        assertThat(scoreMapper.toResponse(semFatores).fatores()).isEmpty();
        assertThat(scoreMapper.toResponse(jsonInvalido).fatores()).isEmpty();
    }

    @Test
    void toResumoDeveMapearCamposPrincipaisDaFila() throws Exception {
        Score score = createScore("ZD-1042", new BigDecimal("0.94"), 1, "Contrato mensal (sem fidelidade)", "[]", "Ajuste de plano", "Agir agora");

        ScoreResumeResponse resumo = scoreMapper.toResumo(score);

        assertThat(resumo.customerId()).isEqualTo("ZD-1042");
        assertThat(resumo.score()).isEqualByComparingTo("0.94");
        assertThat(resumo.posicao()).isEqualTo(1);
        assertThat(resumo.fatorDominante()).isEqualTo("Contrato mensal (sem fidelidade)");
        assertThat(resumo.acaoSugerida()).isEqualTo("Ajuste de plano");
        assertThat(resumo.fila()).isEqualTo("Agir agora");
    }

    private Score createScore(
            String customerId,
            BigDecimal scoreValue,
            Integer posicao,
            String fatorDominante,
            String fatores,
            String acaoSugerida,
            String fila
    ) throws Exception {
        Constructor<Score> ctor = Score.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        Score s = ctor.newInstance();
        ReflectionTestUtils.setField(s, "customerId", customerId);
        ReflectionTestUtils.setField(s, "score", scoreValue);
        ReflectionTestUtils.setField(s, "posicao", posicao);
        ReflectionTestUtils.setField(s, "fatorDominante", fatorDominante);
        ReflectionTestUtils.setField(s, "fatores", fatores);
        ReflectionTestUtils.setField(s, "acaoSugerida", acaoSugerida);
        ReflectionTestUtils.setField(s, "fila", fila);
        ReflectionTestUtils.setField(s, "margemAnual", new BigDecimal("1200.50"));
        ReflectionTestUtils.setField(s, "receitaRisco", new BigDecimal("1128.47"));
        ReflectionTestUtils.setField(s, "lucroEsperado", new BigDecimal("450.00"));
        ReflectionTestUtils.setField(s, "posicaoReceita", 5);
        return s;
    }
}
