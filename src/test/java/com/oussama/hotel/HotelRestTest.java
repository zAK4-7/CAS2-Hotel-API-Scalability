package com.oussama.hotel;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:hotelrest;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "grpc.server.port=9098", "grpc.server.in-process-name=hotel-rest"})
@AutoConfigureMockMvc
class HotelRestTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createThenRead() throws Exception {
        String body = """
                {"clientId":1,"chambreId":1,"dateDebut":"2026-01-10","dateFin":"2026-01-15","preferences":"test"}
                """;
        mockMvc.perform(post("/api/reservations").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.clientNom").value("Nom1"));

        mockMvc.perform(get("/api/reservations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void invalidDatesAreRejected() {
        // The service throws before anything is persisted; MockMvc rethrows the
        // cause instead of turning it into a 500, so the cause is asserted.
        String body = """
                {"clientId":1,"chambreId":1,"dateDebut":"2026-01-15","dateFin":"2026-01-10"}
                """;
        Exception ex = org.junit.jupiter.api.Assertions.assertThrows(Exception.class, () ->
                mockMvc.perform(post("/api/reservations").contentType(MediaType.APPLICATION_JSON).content(body)));
        boolean found = false;
        Throwable cursor = ex;
        while (cursor != null) {
            if (cursor instanceof IllegalArgumentException
                    && String.valueOf(cursor.getMessage()).contains("dateFin must be after dateDebut")) {
                found = true;
                break;
            }
            cursor = cursor.getCause();
        }
        org.junit.jupiter.api.Assertions.assertTrue(found, "an invalid date range must be rejected");
    }
}