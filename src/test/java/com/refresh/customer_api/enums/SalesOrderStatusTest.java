package com.refresh.customer_api.enums;

import org.junit.jupiter.api.Test;

import static com.refresh.customer_api.enums.SalesOrderStatus.*;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

class SalesOrderStatusTest {

    @Test
    void inProcess_bolehDiApproveRejectAtauCancel(){
        assertThat(IN_PROCESS.canTransitionTo(APPROVED)).isTrue();
        assertThat(IN_PROCESS.canTransitionTo(REJECTED)).isTrue();
        assertThat(IN_PROCESS.canTransitionTo(CANCELLED)).isTrue();
    }

    @Test
    void inProcess_tidakBolehLangsungShipped(){
        assertThat(IN_PROCESS.canTransitionTo(SHIPPED)).isFalse();
    }

    @Test
    void approved_bolehShippedAtauCancel(){
        assertThat(APPROVED.canTransitionTo(SHIPPED)).isTrue();
        assertThat(APPROVED.canTransitionTo(CANCELLED)).isTrue();
    }

    @Test
    void statusAkhir_tidakBisaBerubahKeManaPun(){
        for (SalesOrderStatus finalStatus : new SalesOrderStatus[]{SHIPPED,REJECTED,CANCELLED}){
            for (SalesOrderStatus target: SalesOrderStatus.values()){
                assertThat(finalStatus.canTransitionTo(target))
                        .as("%s -> %s seharusnya tidak boleh",finalStatus,target)
                        .isFalse();
            }
        }
    }

    @Test
    void hanyaInProcess_yangBolehDiubah() {
        assertThat(IN_PROCESS.isEditable()).isTrue();
        assertThat(APPROVED.isEditable()).isFalse();
        assertThat(SHIPPED.isEditable()).isFalse();
    }

    @Test
    void fromCode_mengembalikanStatusYangSesuai() {
        assertThat(SalesOrderStatus.fromCode(1)).isEqualTo(IN_PROCESS);
        assertThat(SalesOrderStatus.fromCode(5)).isEqualTo(SHIPPED);
    }

    @Test
    void fromCode_kodeTidakDikenal_melemparException() {
        assertThatThrownBy(() -> SalesOrderStatus.fromCode(9))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("9");
    }
}
