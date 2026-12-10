package com.zerodrop.zerodrop.mapper;

import com.zerodrop.zerodrop.dto.response.ClientResponse;
import com.zerodrop.zerodrop.dto.response.ClientSummaryResponse;
import com.zerodrop.zerodrop.model.Client;
import org.springframework.stereotype.Component;

@Component
public class ClientMapper {

    public ClientResponse toResponse(Client c) {
        return new ClientResponse(
                c.getCustomerId(),
                c.getGender(),
                Integer.valueOf(1).equals(c.getSeniorCitizen()),
                c.getPartner(),
                c.getDependents(),
                c.getTenure(),
                c.getPhoneService(),
                c.getMultipleLines(),
                c.getInternetService(),
                c.getOnlineSecurity(),
                c.getOnlineBackup(),
                c.getDeviceProtection(),
                c.getTechSupport(),
                c.getStreamingTv(),
                c.getStreamingMovies(),
                c.getContract(),
                c.getPaperlessBilling(),
                c.getPaymentMethod(),
                c.getMonthlyCharges(),
                c.getTotalCharges(),
                c.getDatasetSplit(),
                Integer.valueOf(1).equals(c.getChurned())
        );
    }

    public ClientSummaryResponse toSummary(Client c) {
        return new ClientSummaryResponse(
                c.getCustomerId(),
                c.getContract(),
                c.getInternetService(),
                c.getTenure(),
                c.getMonthlyCharges()
        );
    }
}
