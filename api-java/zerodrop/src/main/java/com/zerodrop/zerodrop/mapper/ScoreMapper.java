package com.zerodrop.zerodrop.mapper;

import com.zerodrop.zerodrop.dto.response.ScoreFactorResponse;
import com.zerodrop.zerodrop.dto.response.ScoreResponse;
import com.zerodrop.zerodrop.dto.response.ScoreSummaryResponse;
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
    private static final TypeReference<List<ScoreFactorResponse>> FACTORS_TYPE = new TypeReference<>() {};

    private final JsonMapper jsonMapper;

    public ScoreMapper(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    public ScoreResponse toResponse(Score s) {
        return new ScoreResponse(
                s.getCustomerId(),
                s.getScore(),
                s.getPosition(),
                s.getDominantFactor(),
                parseFactors(s.getFactors(), s.getCustomerId()),
                s.getSuggestedAction(),
                s.getQueue(),
                s.getAnnualMargin(),
                s.getRevenueAtRisk(),
                s.getExpectedProfit(),
                s.getRevenuePosition()
        );
    }

    public ScoreSummaryResponse toSummary(Score s) {
        return new ScoreSummaryResponse(
                s.getCustomerId(),
                s.getScore(),
                s.getPosition(),
                s.getDominantFactor(),
                s.getSuggestedAction(),
                s.getQueue()
        );
    }

    private List<ScoreFactorResponse> parseFactors(String factorsJson, String customerId) {
        if (factorsJson == null || factorsJson.isBlank()) {
            return List.of();
        }
        try {
            List<ScoreFactorResponse> parsed = jsonMapper.readValue(factorsJson, FACTORS_TYPE);
            return parsed != null ? Collections.unmodifiableList(parsed) : List.of();
        } catch (JacksonException ex) {
            log.warn("Failed to deserialize factors JSON for customer {}: {}", customerId, ex.getMessage());
            return List.of();
        }
    }
}
