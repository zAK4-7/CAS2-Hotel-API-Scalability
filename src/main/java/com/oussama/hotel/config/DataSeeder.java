package com.oussama.hotel.config;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.oussama.hotel.domain.Chambre;
import com.oussama.hotel.domain.Client;
import com.oussama.hotel.repo.ChambreRepository;
import com.oussama.hotel.repo.ClientRepository;

/** Seeds a fixed catalogue so every protocol works on identical data. */
@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seed(ClientRepository clients, ChambreRepository chambres) {
        return args -> {
            if (clients.count() > 0) {
                return;
            }
            for (int i = 1; i <= 50; i++) {
                Client c = new Client();
                c.setNom("Nom" + i);
                c.setPrenom("Prenom" + i);
                c.setEmail("client" + i + "@hotel.test");
                c.setTelephone("06000000" + String.format("%02d", i));
                clients.save(c);
            }
            List.of("SIMPLE", "DOUBLE", "SUITE").forEach(type -> {
                for (int i = 0; i < 20; i++) {
                    Chambre ch = new Chambre();
                    ch.setType(type);
                    ch.setPrix(new BigDecimal("80.00").add(new BigDecimal(i * 10)));
                    ch.setDisponible(true);
                    chambres.save(ch);
                }
            });
            System.out.println("Seeded " + clients.count() + " clients and " + chambres.count() + " rooms");
        };
    }
}