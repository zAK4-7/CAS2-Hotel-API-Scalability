package com.oussama.hotel.soap;

import java.time.LocalDate;

import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import com.oussama.hotel.domain.Reservation;
import com.oussama.hotel.service.ReservationService;
import com.oussama.hotel.soap.generated.CreateReservationRequest;
import com.oussama.hotel.soap.generated.CreateReservationResponse;
import com.oussama.hotel.soap.generated.GetReservationRequest;
import com.oussama.hotel.soap.generated.GetReservationResponse;

@Endpoint
public class HotelSoapEndpoint {

    private static final String NS = "http://oussama.com/hotel/soap";

    private final ReservationService service;

    public HotelSoapEndpoint(ReservationService service) {
        this.service = service;
    }

    @PayloadRoot(namespace = NS, localPart = "getReservationRequest")
    @ResponsePayload
    public GetReservationResponse get(@RequestPayload GetReservationRequest request) {
        GetReservationResponse response = new GetReservationResponse();
        response.setReservation(toSoap(service.findById(request.getId())));
        return response;
    }

    @PayloadRoot(namespace = NS, localPart = "createReservationRequest")
    @ResponsePayload
    public CreateReservationResponse create(@RequestPayload CreateReservationRequest request) {
        Reservation created = service.create(
                request.getClientId(),
                request.getChambreId(),
                LocalDate.parse(request.getDateDebut()),
                LocalDate.parse(request.getDateFin()),
                request.getPreferences());
        CreateReservationResponse response = new CreateReservationResponse();
        response.setReservation(toSoap(created));
        return response;
    }

    private com.oussama.hotel.soap.generated.Reservation toSoap(Reservation r) {
        com.oussama.hotel.soap.generated.Reservation type = new com.oussama.hotel.soap.generated.Reservation();
        type.setId(r.getId());
        type.setClientId(r.getClient().getId());
        type.setClientNom(r.getClient().getNom());
        type.setChambreId(r.getChambre().getId());
        type.setChambreType(r.getChambre().getType());
        type.setDateDebut(r.getDateDebut().toString());
        type.setDateFin(r.getDateFin().toString());
        type.setPreferences(r.getPreferences());
        return type;
    }
}