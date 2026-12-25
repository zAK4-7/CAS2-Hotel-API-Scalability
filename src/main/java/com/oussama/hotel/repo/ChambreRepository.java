package com.oussama.hotel.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.oussama.hotel.domain.Chambre;

public interface ChambreRepository extends JpaRepository<Chambre, Long> {
}