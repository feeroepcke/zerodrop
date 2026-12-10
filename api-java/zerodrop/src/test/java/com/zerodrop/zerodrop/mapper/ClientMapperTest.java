package com.zerodrop.zerodrop.mapper;

import com.zerodrop.zerodrop.dto.response.ClientResponse;
import com.zerodrop.zerodrop.dto.response.ClientSummaryResponse;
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
    void toResponseShouldMapAllFieldsAndConvertBooleanFlags() {
        Client client = createClient("7590-VHVEG", 1, 1);

        ClientResponse response = clientMapper.toResponse(client);

        assertThat(response.customerId()).isEqualTo("7590-VHVEG");
        assertThat(response.gender()).isEqualTo("Female");
        assertThat(response.seniorCitizen()).isTrue();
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
        assertThat(response.datasetSplit()).isEqualTo("teste");
        assertThat(response.churned()).isTrue();
    }

    @Test
    void toResponseShouldTreatZeroAndNullFlagsAsFalse() {
        Client withZero = createClient("ZD-1001", 0, 0);
        Client withNull = createClient("ZD-1002", null, null);

        ClientResponse respZero = clientMapper.toResponse(withZero);
        ClientResponse respNull = clientMapper.toResponse(withNull);

        assertThat(respZero.seniorCitizen()).isFalse();
        assertThat(respZero.churned()).isFalse();
        assertThat(respNull.seniorCitizen()).isFalse();
        assertThat(respNull.churned()).isFalse();
    }

    @Test
    void toSummaryShouldMapMainFields() {
        Client client = createClient("7590-VHVEG", 0, 0);

        ClientSummaryResponse summary = clientMapper.toSummary(client);

        assertThat(summary.customerId()).isEqualTo("7590-VHVEG");
        assertThat(summary.contract()).isEqualTo("Month-to-month");
        assertThat(summary.internetService()).isEqualTo("Fiber optic");
        assertThat(summary.tenure()).isEqualTo(12);
        assertThat(summary.monthlyCharges()).isEqualByComparingTo("89.90");
    }

    private Client createClient(String customerId, Integer seniorCitizen, Integer churned) {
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
        ReflectionTestUtils.setField(c, "datasetSplit", "teste");
        ReflectionTestUtils.setField(c, "churned", churned);
        return c;
    }
}
