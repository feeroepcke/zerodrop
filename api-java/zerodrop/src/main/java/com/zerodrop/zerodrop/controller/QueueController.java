package com.zerodrop.zerodrop.controller;

import com.zerodrop.zerodrop.dto.response.ClientSheetResponse;
import com.zerodrop.zerodrop.dto.response.QueueItemResponse;
import com.zerodrop.zerodrop.service.QueueService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/fila")
public class QueueController {

    private final QueueService queueService;

    public QueueController(QueueService queueService) {
        this.queueService = queueService;
    }

    @GetMapping
    public Page<QueueItemResponse> findFila(
            @RequestParam(required = false) String fila,
            @RequestParam(required = false) String acaoSugerida,
            @RequestParam(required = false) String contract,
            @RequestParam(required = false) String internetService,
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) BigDecimal scoreMin,
            @RequestParam(required = false) BigDecimal scoreMax,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return queueService.findFila(
                fila, acaoSugerida, contract, internetService, busca, scoreMin, scoreMax, page, size
        );
    }

    @GetMapping("/{customerId}")
    public ClientSheetResponse findFicha(@PathVariable String customerId) {
        return queueService.findFicha(customerId);
    }
}
