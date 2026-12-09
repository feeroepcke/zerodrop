package com.zerodrop.zerodrop.controller;

import com.zerodrop.zerodrop.dto.request.CreateActionRequest;
import com.zerodrop.zerodrop.dto.request.UpdateActionRequest;
import com.zerodrop.zerodrop.dto.response.ActionEffectivenessResponse;
import com.zerodrop.zerodrop.dto.response.ActionResponse;
import com.zerodrop.zerodrop.service.ActionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/acoes")
public class ActionController {

    private final ActionService actionService;

    public ActionController(ActionService actionService) {
        this.actionService = actionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ActionResponse create(@Valid @RequestBody CreateActionRequest request) {
        return actionService.create(request);
    }

    @GetMapping
    public List<ActionResponse> findAll(
            @RequestParam(required = false) String customerId,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) String responsavel,
            @RequestParam(required = false) String resultado
    ) {
        return actionService.findAll(customerId, tipo, responsavel, resultado);
    }

    @GetMapping("/efetividade")
    public ActionEffectivenessResponse getEfetividade() {
        return actionService.getEfetividade();
    }

    @GetMapping("/{id}")
    public ActionResponse findById(@PathVariable Long id) {
        return actionService.findById(id);
    }

    @GetMapping("/cliente/{customerId}")
    public List<ActionResponse> findByCustomerId(@PathVariable String customerId) {
        return actionService.findByCustomerId(customerId);
    }

    @PatchMapping("/{id}")
    public ActionResponse update(@PathVariable Long id, @Valid @RequestBody UpdateActionRequest request) {
        return actionService.update(id, request);
    }
}
