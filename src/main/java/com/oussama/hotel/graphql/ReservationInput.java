package com.oussama.hotel.graphql;

public record ReservationInput(Long clientId, Long chambreId, String dateDebut, String dateFin, String preferences) {
}