package com.oussama.hotel;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.oussama.hotel.grpc.generated.HotelServiceGrpc;
import com.oussama.hotel.grpc.generated.ReservationReply;
import com.oussama.hotel.grpc.generated.ReservationRequest;
import com.oussama.hotel.service.ReservationService;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

/** Calls the gRPC service over a real channel, like a remote client would. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE,
        properties = {
                "grpc.server.port=9099", "grpc.server.in-process-name=hotel-grpc",
                "spring.datasource.url=jdbc:h2:mem:hotelgrpc;DB_CLOSE_DELAY=-1",
                "spring.jpa.hibernate.ddl-auto=create-drop"})
class HotelGrpcTest {

    @Autowired
    private ReservationService service;

    @Test
    void getReservationOverGrpc() {
        Long id = service.create(1L, 1L, java.time.LocalDate.parse("2026-03-01"),
                java.time.LocalDate.parse("2026-03-05"), "grpc").getId();

        ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", 9099).usePlaintext().build();
        try {
            ReservationReply reply = HotelServiceGrpc.newBlockingStub(channel)
                    .getReservation(ReservationRequest.newBuilder().setId(id).build());
            assertEquals(id.longValue(), reply.getId());
            assertEquals("grpc", reply.getPreferences());
        } finally {
            channel.shutdownNow();
        }
    }
}