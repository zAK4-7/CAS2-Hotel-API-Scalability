package com.oussama.hotel.grpc;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

import com.oussama.hotel.domain.Reservation;
import com.oussama.hotel.grpc.generated.CreateReservationRequest;
import com.oussama.hotel.grpc.generated.DeleteReply;
import com.oussama.hotel.grpc.generated.HotelServiceGrpc;
import com.oussama.hotel.grpc.generated.ReservationReply;
import com.oussama.hotel.grpc.generated.ReservationRequest;
import com.oussama.hotel.service.ReservationService;

import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
public class HotelGrpcService extends HotelServiceGrpc.HotelServiceImplBase {

    private final ReservationService service;

    public HotelGrpcService(ReservationService service) {
        this.service = service;
    }

    @Override
    public void getReservation(ReservationRequest request, StreamObserver<ReservationReply> observer) {
        observer.onNext(toReply(service.findById(request.getId())));
        observer.onCompleted();
    }

    @Override
    public void createReservation(CreateReservationRequest request, StreamObserver<ReservationReply> observer) {
        Reservation created = service.create(
                request.getClientId(),
                request.getChambreId(),
                LocalDate.parse(request.getDateDebut()),
                LocalDate.parse(request.getDateFin()),
                request.getPreferences());
        observer.onNext(toReply(created));
        observer.onCompleted();
    }

    @Override
    public void deleteReservation(ReservationRequest request, StreamObserver<DeleteReply> observer) {
        observer.onNext(DeleteReply.newBuilder().setDeleted(service.delete(request.getId())).build());
        observer.onCompleted();
    }

    private ReservationReply toReply(Reservation r) {
        return ReservationReply.newBuilder()
                .setId(r.getId())
                .setClientId(r.getClient().getId())
                .setClientNom(r.getClient().getNom())
                .setChambreId(r.getChambre().getId())
                .setChambreType(r.getChambre().getType())
                .setDateDebut(r.getDateDebut().toString())
                .setDateFin(r.getDateFin().toString())
                .setPreferences(r.getPreferences() == null ? "" : r.getPreferences())
                .build();
    }
}