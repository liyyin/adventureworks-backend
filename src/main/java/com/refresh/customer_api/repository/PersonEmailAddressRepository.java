package com.refresh.customer_api.repository;

import com.refresh.customer_api.entity.PersonEmailAddress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PersonEmailAddressRepository extends JpaRepository<PersonEmailAddress,Integer> {

    Optional<PersonEmailAddress> findByEmailAddress(String emailAddress);
}
