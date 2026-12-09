package com.zerodrop.zerodrop.controller;

import com.zerodrop.zerodrop.dto.response.ClientResponse;
import com.zerodrop.zerodrop.service.ClientService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
public class ClientController {

    private final ClientService clienteService;


    public ClientController(ClientService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping("/{customerId}")
    public ClientResponse findById(@PathVariable String customerId) {
        return clienteService.findById(customerId);
    }

    @GetMapping("/{customerName}")
    public ClientResponse findByName(@PathVariable String customerName) {
        return clienteService.findByName(customerName);
    }

    @GetMapping()
    public List<ClientResponse> findAll() {
        return clienteService.findAll();
    }
}
