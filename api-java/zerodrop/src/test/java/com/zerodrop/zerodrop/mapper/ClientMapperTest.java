package com.zerodrop.zerodrop.mapper;

import com.zerodrop.zerodrop.dto.response.ClientResponse;
import com.zerodrop.zerodrop.dto.response.ClientResumeResponse;
import com.zerodrop.zerodrop.model.Client;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ClientMapperTest {

    private ClientMapper clientMapper;

    @BeforeEach
    void setUp() {
        clientMapper = new ClientMapper();
    }

    @Test
    void toResponseDeveMapearTodosOsCamposEConverterFlagsBooleanas() {
        Client client = createClient("7590-VHVEG", 1, 1);

        ClientResponse response = clientMapper.toResponse(client);

        assertThat(response.customerId()).isEqualTo("7590-VHVEG");
        assertThat(response.gender()).isEqualTo("Female");
        assertThat(response.idoso()).isTrue();
        assertThat(response.partner()).isEqualTo("Yes");
        assertThat(response.dependents()).isEqualTo("No");
        assertThat(response.tenure()).isEqualTo(12);
        assertThat(response.phoneService()).isEqualTo("Yes");
        assertThat(response.multipleLines()).isEqualTo("No");
        assertThat(response.internetService()).isEqualTo("Fiber optic");
        assertThat(response.onlineSecurity()).isEqualTo("No");
        assertThat(response.onlineBackup()).isEqualTo("Yes");
        assertThat(response.deviceProtection()).isEqualTo("No");
        assertThat(response.techSupport()).isEqualTo("No");
        assertThat(response.streamingTv()).isEqualTo("Yes");
        assertThat(response.streamingMovies()).isEqualTo("No");
        assertThat(response.contract()).isEqualTo("Month-to-month");
        assertThat(response.paperlessBilling()).isEqualTo("Yes");
        assertThat(response.paymentMethod()).isEqualTo("Electronic check");
        assertThat(response.monthlyCharges()).isEqualByComparingTo("89.90");
        assertThat(response.totalCharges()).isEqualByComparingTo("1078.80");
        assertThat(response.conjunto()).isEqualTo("teste");
        assertThat(response.cancelou()).isTrue();
    }

    @Test
    void toResponseDeveTratarFlagsZeroENulasComoFalse() {
        Client comZero = createClient("ZD-1001", 0, 0);
        Client comNulo = createClient("ZD-1002", null, null);

        ClientResponse respZero = clientMapper.toResponse(comZero);
        ClientResponse respNulo = clientMapper.toResponse(comNulo);

        assertThat(respZero.idoso()).isFalse();
        assertThat(respZero.cancelou()).isFalse();
        assertThat(respNulo.idoso()).isFalse();
        assertThat(respNulo.cancelou()).isFalse();
    }

    @Test
    void toResumoDeveMapearCamposPrincipais() {
        Client client = createClient("7590-VHVEG", 0, 0);

        ClientResumeResponse resumo = clientMapper.toResumo(client);

        assertThat(resumo.customerId()).isEqualTo("7590-VHVEG");
        assertThat(resumo.contract()).isEqualTo("Month-to-month");
        assertThat(resumo.internetService()).isEqualTo("Fiber optic");
        assertThat(resumo.tenure()).isEqualTo(12);
        assertThat(resumo.monthlyCharges()).isEqualByComparingTo("89.90");
    }

    private Client createClient(String customerId, Integer seniorCitizen, Integer cancelou) {
        Client c = new Client();
        ReflectionTestUtils.setField(c, "customerId", customerId);
        ReflectionTestUtils.setField(c, "gender", "Female");
        ReflectionTestUtils.setField(c, "seniorCitizen", seniorCitizen);
        ReflectionTestUtils.setField(c, "partner", "Yes");
        ReflectionTestUtils.setField(c, "dependents", "No");
        ReflectionTestUtils.setField(c, "tenure", 12);
        ReflectionTestUtils.setField(c, "phoneService", "Yes");
        ReflectionTestUtils.setField(c, "multipleLines", "No");
        ReflectionTestUtils.setField(c, "internetService", "Fiber optic");
        ReflectionTestUtils.setField(c, "onlineSecurity", "No");
        ReflectionTestUtils.setField(c, "onlineBackup", "Yes");
        ReflectionTestUtils.setField(c, "deviceProtection", "No");
        ReflectionTestUtils.setField(c, "techSupport", "No");
        ReflectionTestUtils.setField(c, "streamingTv", "Yes");
        ReflectionTestUtils.setField(c, "streamingMovies", "No");
        ReflectionTestUtils.setField(c, "contract", "Month-to-month");
        ReflectionTestUtils.setField(c, "paperlessBilling", "Yes");
        ReflectionTestUtils.setField(c, "paymentMethod", "Electronic check");
        ReflectionTestUtils.setField(c, "monthlyCharges", new BigDecimal("89.90"));
        ReflectionTestUtils.setField(c, "totalCharges", new BigDecimal("1078.80"));
        ReflectionTestUtils.setField(c, "conjunto", "teste");
        ReflectionTestUtils.setField(c, "cancelou", cancelou);
        return c;
    }
}
