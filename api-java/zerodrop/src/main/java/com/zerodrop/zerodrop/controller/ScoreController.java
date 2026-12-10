package com.zerodrop.zerodrop.controller;

import com.zerodrop.zerodrop.dto.response.ScoreQueueSummaryResponse;
import com.zerodrop.zerodrop.dto.response.ScoreResponse;
import com.zerodrop.zerodrop.dto.response.ScoreSummaryResponse;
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
            @RequestParam(required = false) String queue,
            @RequestParam(required = false) String suggestedAction,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) BigDecimal scoreMin,
            @RequestParam(required = false) BigDecimal scoreMax
    ) {
        return scoreService.findAll(queue, suggestedAction, search, scoreMin, scoreMax);
    }

    @GetMapping("/queue")
    public Page<ScoreSummaryResponse> findQueue(
            @RequestParam(required = false) String queue,
            @RequestParam(required = false) String suggestedAction,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) BigDecimal scoreMin,
            @RequestParam(required = false) BigDecimal scoreMax,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return scoreService.findQueue(queue, suggestedAction, search, scoreMin, scoreMax, page, size);
    }

    @GetMapping("/summary")
    public ScoreQueueSummaryResponse getQueueSummary() {
        return scoreService.getQueueSummary();
    }

    @GetMapping("/focus/next")
    public ScoreResponse findNextInFocus(
            @RequestParam(required = false) String queue,
            @RequestParam(required = false) Integer afterPosition
    ) {
        return scoreService.findNextInFocus(queue, afterPosition);
    }

    @GetMapping("/{customerId}")
    public ScoreResponse findByCustomerId(@PathVariable String customerId) {
        return scoreService.findByCustomerId(customerId);
    }
}
