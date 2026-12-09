package com.zerodrop.zerodrop.service;

import com.zerodrop.zerodrop.dto.response.ClientResponse;
import com.zerodrop.zerodrop.exception.NotFoundException;
import com.zerodrop.zerodrop.mapper.ClientMapper;
import com.zerodrop.zerodrop.model.Client;
import com.zerodrop.zerodrop.repository.ClientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ClientService {

    private final ClientRepository clienteRepository;
    private final ClientMapper clienteMapper;

    public ClientService(ClientRepository clienteRepository, ClientMapper clienteMapper) {
        this.clienteRepository = clienteRepository;
        this.clienteMapper = clienteMapper;
    }

    public ClientResponse findById(String customerId) {
        return clienteRepository.findById(customerId)
                .map(clienteMapper::toResponse)
                .orElseThrow(() -> new NotFoundException("Cliente", customerId));
    }

    public ClientResponse findByName(String customerName) {
        return clienteRepository.findByName(customerName)
                .map(clienteMapper::toResponse)
                .orElseThrow(() -> new NotFoundException("Cliente", customerName));
    }

    public List<ClientResponse> findAll(){
        return clienteRepository.findAll()
                .stream()
                .map(clienteMapper::toResponse)
                .toList();
    }
}
