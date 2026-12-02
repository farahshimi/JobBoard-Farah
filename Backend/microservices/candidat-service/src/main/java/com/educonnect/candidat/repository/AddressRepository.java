package com.educonnect.candidat.repository;

import com.educonnect.candidat.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AddressRepository extends JpaRepository<Address, Long> {
}