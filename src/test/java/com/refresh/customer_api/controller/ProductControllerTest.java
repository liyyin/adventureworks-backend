package com.refresh.customer_api.controller;

import com.refresh.customer_api.dto.ProductResponse;
import com.refresh.customer_api.exception.ConflictException;
import com.refresh.customer_api.exception.ResourceNotFoundException;
import com.refresh.customer_api.security.JwtService;
import com.refresh.customer_api.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    MockMvc mockMvc;              // "Postman palsu"

    @MockitoBean
    ProductService productService; // service palsu

    @MockitoBean
    JwtService jwtService;

    @Test
    void get_produkAda_200() throws Exception {
        // given: service mengembalikan produk
        when(productService.findById(1)).thenReturn(
                new ProductResponse(1, "Sepeda", "BK-1", "Red", new BigDecimal("150")));

        // when + then: kirim GET /products/1
        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Sepeda"));
    }

    @Test
    void create_namaKosong_400_danServiceTidakDipanggil() throws Exception {
        String body = """
                {
                  "name": "",
                  "productNumber": "BK-1",
                  "standardCost": 100,
                  "listPrice": 150,
                  "safetyStockLevel": 10,
                  "reorderPoint": 5,
                  "daysToManufacture": 1,
                  "sellStartDate": "2026-01-01T00:00:00"
                }
                """;

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());

        verify(productService, never()).create(any());
    }

    @Test
    void get_produkTidakAda_404() throws Exception {
        when(productService.findById(1)).thenThrow(new ResourceNotFoundException("Product",1));

        mockMvc.perform(get("/products/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(containsString("tidak ditemukan")));
    }

    @Test
    void delete_dipakaiSalesOrder_409() throws Exception{

        doThrow(new ConflictException("Produk 'X' tidak bisa dihapus karena masih dipakai di Sales Order"))
                .when(productService).delete(1);

        mockMvc.perform(delete("/products/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(containsString("tidak bisa dihapus")));
    }

    @Test
    void create_sukses_201_danAdaLocation() throws Exception {
        // 1. ATUR: kalau controller minta service bikin produk, service palsu jawab "sudah jadi, id 10"
        when(productService.create(any())).thenReturn(
                new ProductResponse(10, "Sepeda Baru", "BK-10", "Red", new BigDecimal("150")));

        // 2. SIAPKAN BODY: JSON yang valid (semua field wajib terisi)
        String body = """
            {
              "name": "Sepeda Baru",
              "productNumber": "BK-10",
              "standardCost": 100,
              "listPrice": 150,
              "safetyStockLevel": 10,
              "reorderPoint": 5,
              "daysToManufacture": 1,
              "sellStartDate": "2026-01-01T00:00:00"
            }
            """;

        // 3. JALANKAN: kirim POST /products dengan body di atas
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))

                // 4. PERIKSA
                .andExpect(status().isCreated())                                    // status 201
                .andExpect(header().string("Location", endsWith("/products/10")))   // ada alamat produk baru
                .andExpect(jsonPath("$.id").value(10))                              // body berisi id 10
                .andExpect(jsonPath("$.name").value("Sepeda Baru"));               // dan namanya benar
    }
}