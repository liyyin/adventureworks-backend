package com.refresh.customer_api.service;

import com.refresh.customer_api.dto.ProductRequest;
import com.refresh.customer_api.dto.ProductResponse;
import com.refresh.customer_api.entity.Product;
import com.refresh.customer_api.exception.BadRequestException;
import com.refresh.customer_api.exception.ConflictException;
import com.refresh.customer_api.exception.ResourceNotFoundException;
import com.refresh.customer_api.repository.ProductRepository;
import com.refresh.customer_api.repository.SalesOrderHeaderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    ProductRepository productRepository;

    @InjectMocks
    ProductService productService;

    // helper: request valid
    private ProductRequest validRequest() {
        return new ProductRequest(
                "  Sepeda Test  ", "TEST-001", "Red",
                new BigDecimal("100"), new BigDecimal("150"),
                10, 5, 1,
                LocalDateTime.of(2026, 1, 1, 0, 0), null);
    }

    @Test
    void findById_tidakAda_lemparNotFound() {
        // given
        when(productRepository.findById(99)).thenReturn(Optional.empty());

        // when + then
        assertThatThrownBy(() -> productService.findById(99))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void create_namaSudahDipakai_lemparConflict_danTidakSave() {
        // given
        when(productRepository.existsByName("Sepeda Test")).thenReturn(true);

        // when + then
        assertThatThrownBy(() -> productService.create(validRequest()))
                .isInstanceOf(ConflictException.class);

        verify(productRepository, never()).save(any());
    }

    @Test
    void create_endDateSebelumStartDate_lemparBadRequest(){
        ProductRequest productRequest = new ProductRequest(
                "Sepeda Test", "TEST-001", "Red",
                new BigDecimal("100"), new BigDecimal("150"),
                10, 5, 1,
                LocalDateTime.of(2026, 1, 1, 0, 0),
                LocalDateTime.of(2025,12,1,0,0));

        assertThatThrownBy(() -> productService.create(productRequest))
                .isInstanceOf(BadRequestException.class);

        verify(productRepository, never()).existsByName(any());
        verify(productRepository, never()).save(any());
    }

    @Test
    void create_sukses_namaDiTrimDanDikembalikan(){
        // given: save() mengembalikan produk yang dikirim
        when(productRepository.save(any(Product.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        // when: validRequest() punya nama "  Sepeda Test  " (ada spasi)
        ProductResponse response = productService.create(validRequest());

        // then
        assertThat(response.name()).isEqualTo("Sepeda Test");   // spasi hilang -> trim jalan
        assertThat(response.productNumber()).isEqualTo("TEST-001");
        verify(productRepository).save(any(Product.class));     // save dipanggil tepat 1x
    }

    @Test
    void delete_dipakaiSalesOrder_lemparConflict(){
        Product product = new Product();
        product.setName("Sepeda Test");
        when(productRepository.findById(1)).thenReturn(Optional.of(product));

        doThrow(new DataIntegrityViolationException("fk"))
                .when(productRepository).flush();

        assertThatThrownBy(()->productService.delete(1))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("tidak bisa dihapus karena masih dipakai di Sales Order");
    }

    @Test
    void delete_produkTidakAda_lemparNotFound(){
        when(productRepository.findById(1)).thenReturn(Optional.empty());

        assertThatThrownBy(()->productService.delete(1))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("tidak ditemukan");

        verify(productRepository, never()).delete(any());
    }
}