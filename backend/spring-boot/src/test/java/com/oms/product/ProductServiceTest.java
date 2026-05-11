package com.oms.product;

import com.oms.basket.BasketRepository;
import com.oms.common.PagedResponse;
import com.oms.product.dto.ProductRequest;
import com.oms.product.dto.ProductResponse;
import com.oms.product.dto.VariantRequest;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private BasketRepository basketRepository;

    @Mock
    private ProductVariantRepository productVariantRepository;

    @InjectMocks
    private ProductService productService;

    private Product product;
    private ProductRequest request;

    @BeforeEach
    void setUp() {
        product = new Product();
        product.setId("11111111-1111-1111-1111-111111111111");
        product.setName("Widget");
        product.setCode("WGT-001");
        product.setPrice(1500);

        request = new ProductRequest();
        request.setName("Widget");
        request.setCode("WGT-001");
        request.setPrice(1500);
        request.setVariants(List.of(new VariantRequest(null, new BigDecimal("1.5"), 10)));
    }

    @Test
    void create_newCode_savesAndReturnsResponse() {
        when(productRepository.findByCode("WGT-001")).thenReturn(Optional.empty());
        when(productRepository.save(any(Product.class))).thenReturn(product);

        ProductResponse response = productService.create(request);

        assertThat(response.getId()).isEqualTo("11111111-1111-1111-1111-111111111111");
        assertThat(response.getName()).isEqualTo("Widget");
        assertThat(response.getCode()).isEqualTo("WGT-001");
        assertThat(response.getPrice()).isEqualTo(1500);
        verify(productRepository, atLeastOnce()).save(any(Product.class));
    }

    @Test
    void create_duplicateCode_throwsIllegalArgumentException() {
        when(productRepository.findByCode("WGT-001")).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> productService.create(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Product code already exists");

        verify(productRepository, never()).save(any());
    }

    @Test
    void findById_existingId_returnsResponse() {
        when(productRepository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.of(product));

        ProductResponse response = productService.findById("11111111-1111-1111-1111-111111111111");

        assertThat(response.getId()).isEqualTo("11111111-1111-1111-1111-111111111111");
        assertThat(response.getName()).isEqualTo("Widget");
        assertThat(response.getCode()).isEqualTo("WGT-001");
        assertThat(response.getPrice()).isEqualTo(1500);
    }

    @Test
    void findById_unknownId_throwsEntityNotFoundException() {
        when(productRepository.findById("99999999-9999-9999-9999-999999999999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.findById("99999999-9999-9999-9999-999999999999"))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99999999-9999-9999-9999-999999999999");
    }

    @Test
    void update_existingId_updatesAllFields() {
        ProductRequest updateRequest = new ProductRequest();
        updateRequest.setName("Gadget");
        updateRequest.setCode("GDG-002");
        updateRequest.setPrice(2500);
        updateRequest.setVariants(List.of(new VariantRequest(null, new BigDecimal("2"), 5)));

        Product updated = new Product();
        updated.setId("11111111-1111-1111-1111-111111111111");
        updated.setName("Gadget");
        updated.setCode("GDG-002");
        updated.setPrice(2500);

        ProductVariant existingVariant = new ProductVariant();
        existingVariant.setId("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
        existingVariant.setProductId("11111111-1111-1111-1111-111111111111");
        existingVariant.setPower(new BigDecimal("2"));
        existingVariant.setQuantity(5);

        when(productRepository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(updated);
        // mergeVariants loads existing variants, then reloads after deletions, then reloads for validation
        when(productVariantRepository.findByProductId("11111111-1111-1111-1111-111111111111"))
                .thenReturn(List.of(existingVariant));
        when(productVariantRepository.save(any(ProductVariant.class))).thenReturn(existingVariant);

        ProductResponse response = productService.update("11111111-1111-1111-1111-111111111111", updateRequest);

        assertThat(response.getName()).isEqualTo("Gadget");
        assertThat(response.getCode()).isEqualTo("GDG-002");
        assertThat(response.getPrice()).isEqualTo(2500);
    }

    @Test
    void update_unknownId_throwsEntityNotFoundException() {
        when(productRepository.findById("99999999-9999-9999-9999-999999999999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.update("99999999-9999-9999-9999-999999999999", request))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99999999-9999-9999-9999-999999999999");
    }

    @Test
    void delete_existingId_deletesProduct() {
        when(productRepository.findById("11111111-1111-1111-1111-111111111111")).thenReturn(Optional.of(product));

        productService.delete("11111111-1111-1111-1111-111111111111");

        verify(productRepository).delete(product);
    }

    @Test
    void delete_unknownId_throwsEntityNotFoundException() {
        when(productRepository.findById("99999999-9999-9999-9999-999999999999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.delete("99999999-9999-9999-9999-999999999999"))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99999999-9999-9999-9999-999999999999");
    }

    @Test
    void toResponse_mapsAllFields() {
        ProductResponse response = productService.toResponse(product);

        assertThat(response.getId()).isEqualTo("11111111-1111-1111-1111-111111111111");
        assertThat(response.getName()).isEqualTo("Widget");
        assertThat(response.getCode()).isEqualTo("WGT-001");
        assertThat(response.getPrice()).isEqualTo(1500);
    }

    @Test
    void create_zeroPriceIsAllowed() {
        request.setPrice(0);
        request.setVariants(List.of(new VariantRequest(null, new BigDecimal("1.5"), 10)));

        Product zeroProduct = new Product();
        zeroProduct.setId("22222222-2222-2222-2222-222222222222");
        zeroProduct.setName("Widget");
        zeroProduct.setCode("WGT-001");
        zeroProduct.setPrice(0);

        when(productRepository.findByCode("WGT-001")).thenReturn(Optional.empty());
        when(productRepository.save(any(Product.class))).thenReturn(zeroProduct);

        ProductResponse response = productService.create(request);

        assertThat(response.getPrice()).isEqualTo(0);
    }

    @Test
    @SuppressWarnings("unchecked")
    void filter_noFilters_returnsAllProducts() {
        Pageable pageable = PageRequest.of(0, 20);
        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(product), pageable, 1));

        PagedResponse<ProductResponse> result = productService.filter(null, null, null, null, null, null, null, null, pageable);

        assertThat(result.getData()).hasSize(1);
        assertThat(result.getTotal()).isEqualTo(1);
    }

    @Test
    @SuppressWarnings("unchecked")
    void filter_byName_returnsMatchingProducts() {
        Pageable pageable = PageRequest.of(0, 20);
        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(product), pageable, 1));

        PagedResponse<ProductResponse> result = productService.filter("widget", null, null, null, null, null, null, null, pageable);

        assertThat(result.getData()).hasSize(1);
        assertThat(result.getData().get(0).getName()).isEqualTo("Widget");
    }

    @Test
    @SuppressWarnings("unchecked")
    void filter_byCode_returnsMatchingProducts() {
        Pageable pageable = PageRequest.of(0, 20);
        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(product), pageable, 1));

        PagedResponse<ProductResponse> result = productService.filter(null, "WGT", null, null, null, null, null, null, pageable);

        assertThat(result.getData()).hasSize(1);
        assertThat(result.getData().get(0).getCode()).isEqualTo("WGT-001");
    }

    @Test
    @SuppressWarnings("unchecked")
    void filter_inStockTrue_returnsInStockProducts() {
        product.setTotalQuantity(10);
        Pageable pageable = PageRequest.of(0, 20);
        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(product), pageable, 1));

        PagedResponse<ProductResponse> result = productService.filter(null, null, true, null, null, null, null, null, pageable);

        assertThat(result.getData()).hasSize(1);
        assertThat(result.getData().get(0).getTotalQuantity()).isGreaterThan(0);
    }
}
