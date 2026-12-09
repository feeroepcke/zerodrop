package com.zerodrop.zerodrop.controller;

import com.zerodrop.zerodrop.dto.response.ActionCatalogResponse;
import com.zerodrop.zerodrop.service.ActionCatalogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/catalogo")
public class ActionCatalogController {

    private final ActionCatalogService actionCatalogService;

    public ActionCatalogController(ActionCatalogService actionCatalogService) {
        this.actionCatalogService = actionCatalogService;
    }

    @GetMapping
    public List<ActionCatalogResponse> findAll() {
        return actionCatalogService.findAll();
    }

    @GetMapping("/{acao}")
    public ActionCatalogResponse findByAcao(@PathVariable String acao) {
        return actionCatalogService.findByAcao(acao);
    }
}
