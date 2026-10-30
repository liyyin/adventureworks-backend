package com.refresh.customer_api.service;

import com.refresh.customer_api.dto.SalesOrderItemRequest;
import com.refresh.customer_api.dto.SalesOrderUpdateRequest;
import com.refresh.customer_api.entity.SalesOrderHeader;
import com.refresh.customer_api.enums.SalesOrderStatus;
import com.refresh.customer_api.exception.ConflictException;
import com.refresh.customer_api.exception.ResourceNotFoundException;
import com.refresh.customer_api.repository.CustomerRepository;
import com.refresh.customer_api.repository.ProductRepository;
import com.refresh.customer_api.repository.SalesOrderHeaderRepository;
import com.refresh.customer_api.repository.SalesReaonRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SalesOrderServiceTest {
    @Mock
    SalesOrderHeaderRepository salesOrderHeaderRepository;
    @Mock
    CustomerRepository customerRepository;
    @Mock
    ProductRepository productRepository;
    @Mock
    EntityManager entityManager;
    @Mock
    SalesReaonRepository salesReaonRepository;

    @InjectMocks
    SalesOrderService salesOrderService;

    private SalesOrderHeader orderWithStatus(SalesOrderStatus status) {
        SalesOrderHeader h = new SalesOrderHeader();
        h.setId(1);
        h.setSalesOrderNumber("SO-TEST");
        h.changeStatus(status);
        return h;
    }

    @Test
    void approve_orderSudahShipped_lemparConflict_danTidakFlush(){
        when(salesOrderHeaderRepository.findById(1))
                .thenReturn(Optional.of(orderWithStatus(SalesOrderStatus.SHIPPED)));
        //manual
//        try {
//            salesOrderService.approve(1);                 // 1. jalankan
//
//            fail("Seharusnya melempar exception, tapi tidak");   // 2. kalau sampai sini = SALAH
//
//        } catch (ConflictException e) {                   // 3. tangkap exception yang diharapkan
//            assertThat(e.getMessage())                    // 4. cek pesannya
//                    .contains("tidak bisa diubah menjadi Approved");
//        }
        assertThatThrownBy(()-> salesOrderService.approve(1))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("tidak bisa diubah");

        verify(salesOrderHeaderRepository,never()).flush();
    }

    @Test
    void cancel_orderTidakAda_lemparNotFound(){
        when(salesOrderHeaderRepository.findById(1)).thenReturn(Optional.empty());

        assertThatThrownBy(()-> salesOrderService.cancel(1))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("tidak ditemukan");
    }

    @Test
    void ship_orderMasihInProcess_lemparConlict(){
        when(salesOrderHeaderRepository.findById(1))
                .thenReturn(Optional.of(orderWithStatus(SalesOrderStatus.IN_PROCESS)));

        assertThatThrownBy(()->salesOrderService.ship(1))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("tidak bisa diubah");
    }

    @Test
    void update_orderSudahApproved_lemparConlict(){

        SalesOrderUpdateRequest request = new SalesOrderUpdateRequest(LocalDateTime.now().plusDays(7), List.of(new SalesOrderItemRequest(707,1)));

        when(salesOrderHeaderRepository.findById(1))
                .thenReturn(Optional.of(orderWithStatus(SalesOrderStatus.APPROVED)));

        assertThatThrownBy(()->salesOrderService.update(1,request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Hanya order berstatus In process yang bisa diubah.");

        verify(productRepository,never()).findAllById(any());
    }
}
