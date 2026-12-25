package com.oussama.hotel.rest;

import com.oussama.hotel.domain.Reservation;

public final class ReservationMapper {

    private ReservationMapper() {
    }

    public static ReservationDto toDto(Reservation r) {
        return new ReservationDto(
                r.getId(),
                r.getClient().getId(), r.getClient().getNom(), r.getClient().getPrenom(),
                r.getClient().getEmail(), r.getClient().getTelephone(),
                r.getChambre().getId(), r.getChambre().getType(), r.getChambre().getPrix(),
                r.getDateDebut(), r.getDateFin(), r.getPreferences());
    }
}