package com.oussama.hotel.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.oussama.hotel.domain.Chambre;
import com.oussama.hotel.domain.Client;
import com.oussama.hotel.domain.Reservation;
import com.oussama.hotel.repo.ChambreRepository;
import com.oussama.hotel.repo.ClientRepository;
import com.oussama.hotel.repo.ReservationRepository;

import jakarta.transaction.Transactional;

/**
 * Single business layer shared by the four protocols so the comparison only
 * measures the transport, not different implementations.
 */
@Service
public class ReservationService {

    private final ReservationRepository reservations;
    private final ClientRepository clients;
    private final ChambreRepository chambres;

    public ReservationService(ReservationRepository reservations, ClientRepository clients,
                              ChambreRepository chambres) {
        this.reservations = reservations;
        this.clients = clients;
        this.chambres = chambres;
    }

    public List<Reservation> findAll() {
        return reservations.findAll();
    }

    public Reservation findById(Long id) {
        return reservations.findById(id).orElseThrow(() -> new NotFound("Reservation " + id));
    }

    @Transactional
    public Reservation create(Long clientId, Long chambreId, LocalDate debut, LocalDate fin, String preferences) {
        Client client = clients.findById(clientId).orElseThrow(() -> new NotFound("Client " + clientId));
        Chambre chambre = chambres.findById(chambreId).orElseThrow(() -> new NotFound("Chambre " + chambreId));
        validate(debut, fin);

        Reservation reservation = new Reservation();
        reservation.setClient(client);
        reservation.setChambre(chambre);
        reservation.setDateDebut(debut);
        reservation.setDateFin(fin);
        reservation.setPreferences(preferences);
        return reservations.save(reservation);
    }

    @Transactional
    public Reservation update(Long id, LocalDate debut, LocalDate fin, String preferences) {
        Reservation reservation = findById(id);
        validate(debut, fin);
        reservation.setDateDebut(debut);
        reservation.setDateFin(fin);
        reservation.setPreferences(preferences);
        return reservations.save(reservation);
    }

    @Transactional
    public boolean delete(Long id) {
        if (!reservations.existsById(id)) {
            return false;
        }
        reservations.deleteById(id);
        return true;
    }

    private void validate(LocalDate debut, LocalDate fin) {
        if (debut == null || fin == null) {
            throw new IllegalArgumentException("Both dates are required");
        }
        if (fin.isBefore(debut)) {
            throw new IllegalArgumentException("dateFin must be after dateDebut");
        }
    }

    public static class NotFound extends RuntimeException {
        public NotFound(String what) {
            super(what + " not found");
        }
    }
}