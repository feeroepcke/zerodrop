package com.zerodrop.zerodrop.service;

import com.zerodrop.zerodrop.dto.response.ClientResponse;
import com.zerodrop.zerodrop.exception.NotFoundException;
import com.zerodrop.zerodrop.mapper.ClientMapper;
import com.zerodrop.zerodrop.model.Client;
import com.zerodrop.zerodrop.repository.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private ClientRepository clientRepository;

    private ClientService clientService;

    @BeforeEach
    void setUp() {
        clientService = new ClientService(clientRepository, new ClientMapper());
    }

    @Test
    void findByIdDeveRetornarClienteQuandoExistir() {
        Client client = createClient("7590-VHVEG", "Month-to-month", "Fiber optic", 1, 0);
        when(clientRepository.findById("7590-VHVEG")).thenReturn(Optional.of(client));

        ClientResponse response = clientService.findById("7590-VHVEG");

        assertThat(response.customerId()).isEqualTo("7590-VHVEG");
        assertThat(response.contract()).isEqualTo("Month-to-month");
        assertThat(response.internetService()).isEqualTo("Fiber optic");
        assertThat(response.idoso()).isTrue();
        assertThat(response.cancelou()).isFalse();
    }

    @Test
    void findByIdDeveLancarNotFoundQuandoNaoExistir() {
        when(clientRepository.findById("INEXISTENTE")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clientService.findById("INEXISTENTE"))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("INEXISTENTE");
    }

    @Test
    void findByNameDeveRetornarClienteQuandoExistir() {
        Client client = createClient("ZD-1042", "One year", "DSL", 0, 1);
        when(clientRepository.findByName("Mariana Costa")).thenReturn(Optional.of(client));

        ClientResponse response = clientService.findByName("Mariana Costa");

        assertThat(response.customerId()).isEqualTo("ZD-1042");
        assertThat(response.contract()).isEqualTo("One year");
        assertThat(response.cancelou()).isTrue();
    }

    @Test
    void findByNameDeveLancarNotFoundQuandoNaoExistir() {
        when(clientRepository.findByName("Desconhecido")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clientService.findByName("Desconhecido"))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Desconhecido");
    }

    @Test
    void findAllDeveRetornarListaDeClientesMapeados() {
        Client c1 = createClient("ZD-1042", "Month-to-month", "Fiber optic", 0, 0);
        Client c2 = createClient("ZD-1043", "Two year", "DSL", 1, 1);
        when(clientRepository.findAll()).thenReturn(List.of(c1, c2));

        List<ClientResponse> result = clientService.findAll();

        assertThat(result).hasSize(2);
        assertThat(result).extracting(ClientResponse::customerId)
                .containsExactly("ZD-1042", "ZD-1043");
    }

    @Test
    void findAllDeveRetornarListaVaziaQuandoNaoHouverClientes() {
        when(clientRepository.findAll()).thenReturn(List.of());

        List<ClientResponse> result = clientService.findAll();

        assertThat(result).isEmpty();
    }

    private Client createClient(
            String customerId,
            String contract,
            String internetService,
            Integer seniorCitizen,
            Integer cancelou
    ) {
        Client c = new Client();
        ReflectionTestUtils.setField(c, "customerId", customerId);
        ReflectionTestUtils.setField(c, "contract", contract);
        ReflectionTestUtils.setField(c, "internetService", internetService);
        ReflectionTestUtils.setField(c, "seniorCitizen", seniorCitizen);
        ReflectionTestUtils.setField(c, "cancelou", cancelou);
        ReflectionTestUtils.setField(c, "tenure", 6);
        ReflectionTestUtils.setField(c, "monthlyCharges", new BigDecimal("99.90"));
        ReflectionTestUtils.setField(c, "totalCharges", new BigDecimal("599.40"));
        return c;
    }
}
