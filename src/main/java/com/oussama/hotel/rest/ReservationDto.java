package com.oussama.hotel.rest;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Flat reservation payload shared by every protocol. */
public record ReservationDto(
        Long id,
        Long clientId, String clientNom, String clientPrenom, String clientEmail, String clientTelephone,
        Long chambreId, String chambreType, BigDecimal chambrePrix,
        LocalDate dateDebut, LocalDate dateFin,
        String preferences) {
}