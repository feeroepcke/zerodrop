package com.zerodrop.zerodrop.controller;

import com.zerodrop.zerodrop.dto.response.ClientSheetResponse;
import com.zerodrop.zerodrop.dto.response.FocusNextClientResponse;
import com.zerodrop.zerodrop.dto.response.QueueItemResponse;
import com.zerodrop.zerodrop.dto.response.QueueSummaryResponse;
import com.zerodrop.zerodrop.service.QueueService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/queue")
public class QueueController {

    private final QueueService queueService;

    public QueueController(QueueService queueService) {
        this.queueService = queueService;
    }

    @GetMapping
    public Page<QueueItemResponse> findQueue(
            @RequestParam(required = false) String queue,
            @RequestParam(required = false) String suggestedAction,
            @RequestParam(required = false) String contract,
            @RequestParam(required = false) String internetService,
            @RequestParam(required = false) String approachStatus,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) BigDecimal scoreMin,
            @RequestParam(required = false) BigDecimal scoreMax,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return queueService.findQueue(
                queue, suggestedAction, contract, internetService, approachStatus, search, scoreMin, scoreMax, page, size
        );
    }

    @GetMapping("/summary")
    public QueueSummaryResponse getSummary() {
        return queueService.getSummary();
    }

    @GetMapping("/focus/next")
    public FocusNextClientResponse findNextInFocus(
            @RequestParam(required = false) String queue,
            @RequestParam(required = false) Integer afterPosition,
            @RequestParam(defaultValue = "true") boolean onlyUnapproached,
            @RequestParam(defaultValue = "15") int dailyGoal
    ) {
        return queueService.findNextInFocus(queue, afterPosition, onlyUnapproached, dailyGoal);
    }

    @GetMapping("/{customerId}")
    public ClientSheetResponse findClientSheet(@PathVariable String customerId) {
        return queueService.findClientSheet(customerId);
    }
}
