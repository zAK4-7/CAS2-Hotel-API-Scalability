package com.oussama.hotel.graphql;

import java.time.LocalDate;
import java.util.List;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import com.oussama.hotel.rest.ReservationDto;
import com.oussama.hotel.rest.ReservationMapper;
import com.oussama.hotel.service.ReservationService;

@Controller
public class ReservationGraphQL {

    private final ReservationService service;

    public ReservationGraphQL(ReservationService service) {
        this.service = service;
    }

    @QueryMapping
    public List<ReservationDto> reservations() {
        return service.findAll().stream().map(ReservationMapper::toDto).toList();
    }

    @QueryMapping
    public ReservationDto reservation(@Argument Long id) {
        return ReservationMapper.toDto(service.findById(id));
    }

    @MutationMapping
    public ReservationDto createReservation(@Argument("input") ReservationInput input) {
        return ReservationMapper.toDto(service.create(input.clientId(), input.chambreId(),
                LocalDate.parse(input.dateDebut()), LocalDate.parse(input.dateFin()), input.preferences()));
    }

    @MutationMapping
    public ReservationDto updateReservation(@Argument Long id, @Argument("input") ReservationInput input) {
        return ReservationMapper.toDto(service.update(id,
                LocalDate.parse(input.dateDebut()), LocalDate.parse(input.dateFin()), input.preferences()));
    }

    @MutationMapping
    public Boolean deleteReservation(@Argument Long id) {
        return service.delete(id);
    }

}