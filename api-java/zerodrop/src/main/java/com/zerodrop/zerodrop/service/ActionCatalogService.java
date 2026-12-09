package com.zerodrop.zerodrop.service;

import com.zerodrop.zerodrop.dto.response.ActionCatalogResponse;
import com.zerodrop.zerodrop.exception.NotFoundException;
import com.zerodrop.zerodrop.mapper.ActionCatalogMapper;
import com.zerodrop.zerodrop.repository.ActionCatalogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ActionCatalogService {

    private final ActionCatalogRepository actionCatalogRepository;
    private final ActionCatalogMapper actionCatalogMapper;

    public ActionCatalogService(
            ActionCatalogRepository actionCatalogRepository,
            ActionCatalogMapper actionCatalogMapper
    ) {
        this.actionCatalogRepository = actionCatalogRepository;
        this.actionCatalogMapper = actionCatalogMapper;
    }

    public List<ActionCatalogResponse> findAll() {
        return actionCatalogRepository.findAllByOrderByAcaoAsc()
                .stream()
                .map(actionCatalogMapper::toResponse)
                .toList();
    }

    public ActionCatalogResponse findByAcao(String acao) {
        return actionCatalogRepository.findByAcaoIgnoreCase(acao)
                .map(actionCatalogMapper::toResponse)
                .orElseThrow(() -> new NotFoundException("Ação no catálogo", acao));
    }
}
