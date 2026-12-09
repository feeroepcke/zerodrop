package com.zerodrop.zerodrop.mapper;

import com.zerodrop.zerodrop.dto.response.ScoreFactorResponse;
import com.zerodrop.zerodrop.dto.response.ScoreResponse;
import com.zerodrop.zerodrop.dto.response.ScoreResumeResponse;
import com.zerodrop.zerodrop.model.Score;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.Collections;
import java.util.List;

@Component
public class ScoreMapper {

    private static final Logger log = LoggerFactory.getLogger(ScoreMapper.class);
    private static final TypeReference<List<ScoreFactorResponse>> FATORES_TYPE = new TypeReference<>() {};

    private final JsonMapper jsonMapper;

    public ScoreMapper(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    public ScoreResponse toResponse(Score s) {
        return new ScoreResponse(
                s.getCustomerId(),
                s.getScore(),
                s.getPosicao(),
                s.getFatorDominante(),
                parseFatores(s.getFatores(), s.getCustomerId()),
                s.getAcaoSugerida(),
                s.getFila(),
                s.getMargemAnual(),
                s.getReceitaRisco(),
                s.getLucroEsperado(),
                s.getPosicaoReceita()
        );
    }

    public ScoreResumeResponse toResumo(Score s) {
        return new ScoreResumeResponse(
                s.getCustomerId(),
                s.getScore(),
                s.getPosicao(),
                s.getFatorDominante(),
                s.getAcaoSugerida(),
                s.getFila()
        );
    }

    private List<ScoreFactorResponse> parseFatores(String fatoresJson, String customerId) {
        if (fatoresJson == null || fatoresJson.isBlank()) {
            return List.of();
        }
        try {
            List<ScoreFactorResponse> parsed = jsonMapper.readValue(fatoresJson, FATORES_TYPE);
            return parsed != null ? Collections.unmodifiableList(parsed) : List.of();
        } catch (JacksonException ex) {
            log.warn("Falha ao deserializar JSON de fatores para o cliente {}: {}", customerId, ex.getMessage());
            return List.of();
        }
    }
}
