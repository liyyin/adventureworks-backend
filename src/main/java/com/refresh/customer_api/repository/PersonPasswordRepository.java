package com.refresh.customer_api.repository;

import com.refresh.customer_api.entity.PersonPassword;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonPasswordRepository extends JpaRepository<PersonPassword,Integer> {
}
