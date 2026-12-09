package com.zerodrop.zerodrop.service;

import com.zerodrop.zerodrop.dto.response.ActionCatalogResponse;
import com.zerodrop.zerodrop.exception.NotFoundException;
import com.zerodrop.zerodrop.mapper.ActionCatalogMapper;
import com.zerodrop.zerodrop.model.ActionCatalog;
import com.zerodrop.zerodrop.repository.ActionCatalogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Constructor;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ActionCatalogServiceTest {

    @Mock
    private ActionCatalogRepository actionCatalogRepository;

    private ActionCatalogService actionCatalogService;

    @BeforeEach
    void setUp() {
        actionCatalogService = new ActionCatalogService(actionCatalogRepository, new ActionCatalogMapper());
    }

    @Test
    void findAllShouldReturnCatalogWithCalculatedTotalCost() throws Exception {
        ActionCatalog item = createCatalog("Ajuste de plano", "15.00", "35.50", "0.42");
        when(actionCatalogRepository.findAllByOrderByActionAsc()).thenReturn(List.of(item));

        List<ActionCatalogResponse> result = actionCatalogService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).action()).isEqualTo("Ajuste de plano");
        assertThat(result.get(0).totalCost()).isEqualByComparingTo("50.50");
        assertThat(result.get(0).saveRate()).isEqualByComparingTo("0.42");
    }

    @Test
    void findByActionShouldThrowNotFoundWhenMissing() {
        when(actionCatalogRepository.findByActionIgnoreCase("Unknown")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> actionCatalogService.findByAction("Unknown"))
                .isInstanceOf(NotFoundException.class);
    }

    private ActionCatalog createCatalog(String action, String contactCost, String offerCost, String saveRate) throws Exception {
        Constructor<ActionCatalog> ctor = ActionCatalog.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        ActionCatalog c = ctor.newInstance();
        ReflectionTestUtils.setField(c, "action", action);
        ReflectionTestUtils.setField(c, "contactCost", new BigDecimal(contactCost));
        ReflectionTestUtils.setField(c, "offerCost", new BigDecimal(offerCost));
        ReflectionTestUtils.setField(c, "saveRate", new BigDecimal(saveRate));
        return c;
    }
}
