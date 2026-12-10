package com.zerodrop.zerodrop.mapper;

import com.zerodrop.zerodrop.dto.response.ActionCatalogResponse;
import com.zerodrop.zerodrop.model.ActionCatalog;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ActionCatalogMapper {

    public ActionCatalogResponse toResponse(ActionCatalog c) {
        BigDecimal contact = c.getContactCost() != null ? c.getContactCost() : BigDecimal.ZERO;
        BigDecimal offer = c.getOfferCost() != null ? c.getOfferCost() : BigDecimal.ZERO;

        return new ActionCatalogResponse(
                c.getAction(),
                c.getContactCost(),
                c.getOfferCost(),
                contact.add(offer),
                c.getSaveRate()
        );
    }
}
