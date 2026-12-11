package com.moviebooking.booking;

import com.jayway.jsonpath.JsonPath;
import com.moviebooking.booking.client.NotificationGateway;
import com.moviebooking.booking.client.ShowGateway;
import com.moviebooking.booking.dto.ShowDto;
import com.moviebooking.common.security.AuthUser;
import com.moviebooking.common.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"eureka.client.enabled=false", "spring.cloud.discovery.enabled=false"})
@AutoConfigureMockMvc
class BookingFlowIT {
    @Autowired MockMvc mvc;
    @Autowired JwtUtil jwt;
    @MockBean ShowGateway shows;
    @MockBean NotificationGateway notifications;

    private String token(long id) {
        return "Bearer " + jwt.generateAccessToken(new AuthUser(id, "u" + id + "@test.com", "User " + id, List.of("ROLE_USER")));
    }

    @Test
    void fullFlow_lock_preventDoubleBooking_confirm_history_cancel() throws Exception {
        when(shows.getShow(999L)).thenReturn(new ShowDto(999L, 1L, "Pushpa 2", 1L, "AMB Cinemas", 112,
                LocalDateTime.now().plusDays(2), new BigDecimal("200"), 1, "Telugu", "IMAX", "Hyderabad"));

        mvc.perform(post("/bookings").contentType(MediaType.APPLICATION_JSON).content("{\"showId\":999,\"seats\":[\"C5\"]}"))
                .andExpect(status().isUnauthorized());

        String res = mvc.perform(post("/bookings").header("Authorization", token(1)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"showId\":999,\"seats\":[\"C5\",\"C6\"]}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.data.bookingStatus").value("PENDING"))
                .andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(res, "$.data.id");

        // another user tries the same seat -> conflict
        mvc.perform(post("/bookings").header("Authorization", token(2)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"showId\":999,\"seats\":[\"C6\"]}"))
                .andExpect(status().isConflict());

        // someone else cannot pay for it
        mvc.perform(post("/bookings/" + id + "/confirm").header("Authorization", token(2)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"method\":\"UPI\"}"))
                .andExpect(status().isForbidden());

        mvc.perform(post("/bookings/" + id + "/confirm").header("Authorization", token(1)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"method\":\"UPI\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.bookingStatus").value("CONFIRMED"));

        mvc.perform(get("/bookings/shows/999/seats").header("Authorization", token(1)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.seatStatus.C5").value("BOOKED"));

        mvc.perform(get("/bookings/my").header("Authorization", token(1)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.content[0].id").value(id));

        mvc.perform(post("/bookings/" + id + "/cancel").header("Authorization", token(1)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.bookingStatus").value("CANCELLED"));

        // seats are free again
        mvc.perform(post("/bookings").header("Authorization", token(2)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"showId\":999,\"seats\":[\"C6\"]}"))
                .andExpect(status().isCreated());
    }

    @Test
    void adminEndpoint_isForbiddenForNormalUser() throws Exception {
        mvc.perform(get("/bookings/admin/all").header("Authorization", token(1))).andExpect(status().isForbidden());
    }
}
