package com.zerodrop.zerodrop.mapper;

import com.zerodrop.zerodrop.dto.response.ActionResponse;
import com.zerodrop.zerodrop.model.Action;
import org.springframework.stereotype.Component;

@Component
public class ActionMapper {

    public ActionResponse toResponse(Action a) {
        return new ActionResponse(
                a.getId(),
                a.getCustomerId(),
                a.getTipo(),
                a.getData(),
                a.getResponsavel(),
                a.getResultado(),
                a.getObservacao()
        );
    }
}
