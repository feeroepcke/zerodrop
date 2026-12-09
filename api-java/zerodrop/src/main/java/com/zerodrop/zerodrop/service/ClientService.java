package com.zerodrop.zerodrop.service;

import com.zerodrop.zerodrop.dto.response.ClientResponse;
import com.zerodrop.zerodrop.exception.NotFoundException;
import com.zerodrop.zerodrop.mapper.ClientMapper;
import com.zerodrop.zerodrop.repository.ClientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ClientService {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;

    public ClientService(ClientRepository clientRepository, ClientMapper clientMapper) {
        this.clientRepository = clientRepository;
        this.clientMapper = clientMapper;
    }

    public ClientResponse findById(String customerId) {
        return clientRepository.findById(customerId)
                .map(clientMapper::toResponse)
                .orElseThrow(() -> new NotFoundException("Client", customerId));
    }

    public List<ClientResponse> findAll() {
        return clientRepository.findAll()
                .stream()
                .map(clientMapper::toResponse)
                .toList();
    }
}
