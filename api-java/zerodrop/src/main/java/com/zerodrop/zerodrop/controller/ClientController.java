package com.zerodrop.zerodrop.controller;

import com.zerodrop.zerodrop.dto.response.ClientResponse;
import com.zerodrop.zerodrop.service.ClientService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping("/{customerId}")
    public ClientResponse findById(@PathVariable String customerId) {
        return clientService.findById(customerId);
    }

    @GetMapping
    public List<ClientResponse> findAll() {
        return clientService.findAll();
    }
}
