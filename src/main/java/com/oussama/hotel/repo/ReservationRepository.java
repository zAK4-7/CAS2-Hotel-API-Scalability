package com.oussama.hotel.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.oussama.hotel.domain.Reservation;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
}