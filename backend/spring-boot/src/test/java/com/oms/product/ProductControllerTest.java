package com.oms.product;

import com.oms.common.PagedResponse;
import com.oms.product.dto.ProductResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * MockMvc smoke tests for ProductController.
 *
 * Uses standalone setup — no Spring context or database required.
 * Validates: Requirements 1.1, 1.2, 1.3, 1.4
 */
@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock
    private ProductService productService;

    @InjectMocks
    private ProductController productController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(productController)
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();
    }

    /**
     * When no sort parameter is provided, @PageableDefault must apply sort=name,asc.
     * Validates: Requirements 1.1, 1.2
     */
    @Test
    void filter_noSortParam_defaultSortIsNameAsc() throws Exception {
        PagedResponse<ProductResponse> emptyResponse =
                PagedResponse.of(List.of(), 0, 20, 0L);

        when(productService.filter(isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), any(Pageable.class)))
                .thenReturn(emptyResponse);

        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20));

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(productService).filter(isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), pageableCaptor.capture());

        Pageable captured = pageableCaptor.getValue();
        Sort.Order order = captured.getSort().getOrderFor("name");

        assertThat(order).isNotNull();
        assertThat(order.getDirection()).isEqualTo(Sort.Direction.ASC);
        assertThat(captured.getPageSize()).isEqualTo(20);
    }

    /**
     * When an explicit sort param is provided it overrides the default.
     * Validates: Requirements 1.3
     */
    @Test
    void filter_explicitSortParam_overridesDefault() throws Exception {
        PagedResponse<ProductResponse> emptyResponse =
                PagedResponse.of(List.of(), 0, 20, 0L);

        when(productService.filter(isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), any(Pageable.class)))
                .thenReturn(emptyResponse);

        mockMvc.perform(get("/api/v1/products").param("sort", "code,desc"))
                .andExpect(status().isOk());

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(productService).filter(isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), pageableCaptor.capture());

        Pageable captured = pageableCaptor.getValue();
        Sort.Order order = captured.getSort().getOrderFor("code");

        assertThat(order).isNotNull();
        assertThat(order.getDirection()).isEqualTo(Sort.Direction.DESC);
    }

    /**
     * Endpoint returns HTTP 200 with a valid PagedResponse structure.
     * Validates: Requirements 1.4
     */
    @Test
    void filter_returnsOkWithPagedResponseStructure() throws Exception {
        PagedResponse<ProductResponse> emptyResponse =
                PagedResponse.of(List.of(), 0, 20, 0L);

        when(productService.filter(isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), any(Pageable.class)))
                .thenReturn(emptyResponse);

        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.page").isNumber())
                .andExpect(jsonPath("$.size").isNumber())
                .andExpect(jsonPath("$.total").isNumber());
    }
}
