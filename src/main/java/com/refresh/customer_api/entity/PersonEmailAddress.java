package com.refresh.customer_api.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "EmailAddress",schema = "Person")
@Getter
@Setter
public class PersonEmailAddress {
    @Id
    @Column(name = "BusinessEntityID")
    private Integer businessEntityId;

    @Column(name = "EmailAddress")
    private String emailAddress;
}
