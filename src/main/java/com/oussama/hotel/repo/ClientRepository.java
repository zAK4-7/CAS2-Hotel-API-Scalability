package com.oussama.hotel.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.oussama.hotel.domain.Client;

public interface ClientRepository extends JpaRepository<Client, Long> {
}