package com.moviebooking.movie;

import com.moviebooking.common.security.AuthUser;
import com.moviebooking.common.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.greaterThan;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {"eureka.client.enabled=false", "spring.cloud.discovery.enabled=false"})
@AutoConfigureMockMvc
class MovieControllerIT {
    @Autowired MockMvc mvc;
    @Autowired JwtUtil jwt;

    private static final String BODY = "{\"title\":\"IT Movie\",\"language\":\"Telugu\",\"genre\":\"Drama\",\"duration\":120,"
            + "\"rating\":7.5,\"releaseDate\":\"2025-06-01\",\"posterUrl\":\"og.svg\",\"description\":\"d\","
            + "\"languages\":[\"Telugu\",\"Hindi\"],\"formats\":[\"2D\",\"3D\"]}";

    private String token(String role) {
        return "Bearer " + jwt.generateAccessToken(new AuthUser(9L, "x@test.com", "X", List.of(role)));
    }

    @Test
    void publicList_returnsSeededMovies_withPaginationAndSearch() throws Exception {
        mvc.perform(get("/movies?size=5&sort=rating,desc")).andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalElements").value(greaterThan(7)))
                .andExpect(jsonPath("$.data.content.length()").value(5));
        mvc.perform(get("/movies?search=pushpa")).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].title").value("Pushpa 2"));
    }

    @Test
    void filterByLanguageAndFormat_andByIds() throws Exception {
        mvc.perform(get("/movies?format=4DX&size=20")).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(1))
                .andExpect(jsonPath("$.data.content[0].title").value("Kalki 2898 AD"));
        mvc.perform(get("/movies?language=English&size=20")).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(1));
        mvc.perform(get("/movies?ids=1,2&size=20")).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content.length()").value(2))
                .andExpect(jsonPath("$.data.content[0].languages.length()").value(org.hamcrest.Matchers.greaterThan(1)));
    }

    @Test
    void getUnknownMovie_returns404() throws Exception {
        mvc.perform(get("/movies/9999")).andExpect(status().isNotFound());
    }

    @Test
    void create_withoutToken_401_withUserRole_403_withAdmin_201_thenUpdateAndDelete() throws Exception {
        mvc.perform(post("/movies").contentType(MediaType.APPLICATION_JSON).content(BODY)).andExpect(status().isUnauthorized());
        mvc.perform(post("/movies").header("Authorization", token("ROLE_USER")).contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isForbidden());

        String res = mvc.perform(post("/movies").header("Authorization", token("ROLE_ADMIN")).contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        int id = com.jayway.jsonpath.JsonPath.read(res, "$.data.id");

        mvc.perform(put("/movies/" + id).header("Authorization", token("ROLE_ADMIN")).contentType(MediaType.APPLICATION_JSON)
                        .content(BODY.replace("IT Movie", "IT Movie 2")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.title").value("IT Movie 2"));
        mvc.perform(delete("/movies/" + id).header("Authorization", token("ROLE_ADMIN"))).andExpect(status().isOk());
        mvc.perform(get("/movies/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void create_withInvalidBody_returns400() throws Exception {
        mvc.perform(post("/movies").header("Authorization", token("ROLE_ADMIN")).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.success").value(false));
    }
}
