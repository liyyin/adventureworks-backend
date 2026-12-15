package com.refresh.customer_api.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "Password", schema = "Person")
@Getter
@Setter
public class PersonPassword {

    @Id
    @Column(name = "BusinessEntityID")
    private Integer businessEntityId;

    @Column(name = "PasswordHash")
    private String passwordHash;

    @Column(name = "PasswordSalt")
    private String passwordSalt;
}