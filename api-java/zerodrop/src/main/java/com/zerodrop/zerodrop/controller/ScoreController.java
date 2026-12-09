package com.zerodrop.zerodrop.controller;

import com.zerodrop.zerodrop.dto.response.ScoreQueueSummaryResponse;
import com.zerodrop.zerodrop.dto.response.ScoreResponse;
import com.zerodrop.zerodrop.dto.response.ScoreResumeResponse;
import com.zerodrop.zerodrop.service.ScoreService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/scores")
public class ScoreController {

    private final ScoreService scoreService;

    public ScoreController(ScoreService scoreService) {
        this.scoreService = scoreService;
    }

    @GetMapping
    public List<ScoreResponse> findAll(
            @RequestParam(required = false) String fila,
            @RequestParam(required = false) String acaoSugerida,
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) BigDecimal scoreMin,
            @RequestParam(required = false) BigDecimal scoreMax
    ) {
        return scoreService.findAll(fila, acaoSugerida, busca, scoreMin, scoreMax);
    }

    @GetMapping("/fila")
    public Page<ScoreResumeResponse> findFila(
            @RequestParam(required = false) String fila,
            @RequestParam(required = false) String acaoSugerida,
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) BigDecimal scoreMin,
            @RequestParam(required = false) BigDecimal scoreMax,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return scoreService.findFila(fila, acaoSugerida, busca, scoreMin, scoreMax, page, size);
    }

    @GetMapping("/resumo")
    public ScoreQueueSummaryResponse getResumoFila() {
        return scoreService.getResumoFila();
    }

    @GetMapping("/foco/proximo")
    public ScoreResponse findNextInFocus(
            @RequestParam(required = false) String fila,
            @RequestParam(required = false) Integer aposPosicao
    ) {
        return scoreService.findNextInFocus(fila, aposPosicao);
    }

    @GetMapping("/{customerId}")
    public ScoreResponse findByCustomerId(@PathVariable String customerId) {
        return scoreService.findByCustomerId(customerId);
    }
}
