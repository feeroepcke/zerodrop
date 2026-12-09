package com.zerodrop.zerodrop.mapper;

import com.zerodrop.zerodrop.dto.response.ActionCatalogResponse;
import com.zerodrop.zerodrop.model.ActionCatalog;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ActionCatalogMapper {

    public ActionCatalogResponse toResponse(ActionCatalog c) {
        BigDecimal contato = c.getCustoContato() != null ? c.getCustoContato() : BigDecimal.ZERO;
        BigDecimal oferta = c.getCustoOferta() != null ? c.getCustoOferta() : BigDecimal.ZERO;

        return new ActionCatalogResponse(
                c.getAcao(),
                c.getCustoContato(),
                c.getCustoOferta(),
                contato.add(oferta),
                c.getTaxaSalvamento()
        );
    }
}
