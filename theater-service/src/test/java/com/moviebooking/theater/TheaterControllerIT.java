package com.moviebooking.theater;

import com.moviebooking.common.security.AuthUser;
import com.moviebooking.common.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"eureka.client.enabled=false", "spring.cloud.discovery.enabled=false"})
@AutoConfigureMockMvc
class TheaterControllerIT {
    @Autowired MockMvc mvc;
    @Autowired JwtUtil jwt;

    private static final String BODY = "{\"name\":\"IT Cinema\",\"city\":\"Vizag\",\"address\":\"Beach Road\",\"totalSeats\":96}";

    private String token(String role) {
        return "Bearer " + jwt.generateAccessToken(new AuthUser(9L, "x@test.com", "X", List.of(role)));
    }

    @Test
    void publicList_hasFiveSeededTheaters() throws Exception {
        mvc.perform(get("/theaters?city=Hyderabad")).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(5));
    }

    @Test
    void cities_andCityFilter() throws Exception {
        mvc.perform(get("/theaters/cities")).andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(5));
        mvc.perform(get("/theaters?city=Chennai")).andExpect(status().isOk()).andExpect(jsonPath("$.data.content.length()").value(3));
    }

    @Test
    void crud_requiresAdmin() throws Exception {
        mvc.perform(post("/theaters").contentType(MediaType.APPLICATION_JSON).content(BODY)).andExpect(status().isUnauthorized());
        mvc.perform(post("/theaters").header("Authorization", token("ROLE_USER")).contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isForbidden());
        String res = mvc.perform(post("/theaters").header("Authorization", token("ROLE_ADMIN")).contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        int id = com.jayway.jsonpath.JsonPath.read(res, "$.data.id");
        mvc.perform(put("/theaters/" + id).header("Authorization", token("ROLE_ADMIN")).contentType(MediaType.APPLICATION_JSON)
                        .content(BODY.replace("IT Cinema", "IT Cinema 2")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.name").value("IT Cinema 2"));
        mvc.perform(delete("/theaters/" + id).header("Authorization", token("ROLE_ADMIN"))).andExpect(status().isOk());
    }
}
