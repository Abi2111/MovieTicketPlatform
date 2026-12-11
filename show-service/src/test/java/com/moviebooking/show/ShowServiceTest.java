package com.moviebooking.show;

import com.moviebooking.common.exception.BadRequestException;
import com.moviebooking.show.client.MovieGateway;
import com.moviebooking.show.client.TheaterGateway;
import com.moviebooking.show.dto.MovieDto;
import com.moviebooking.show.dto.ShowRequest;
import com.moviebooking.show.dto.ShowResponse;
import com.moviebooking.show.dto.TheaterDto;
import com.moviebooking.show.entity.Show;
import com.moviebooking.show.mapper.ShowMapper;
import com.moviebooking.show.mapper.ShowMapperImpl;
import com.moviebooking.show.repository.ShowRepository;
import com.moviebooking.show.service.ShowService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShowServiceTest {
    @Mock ShowRepository repository;
    @Mock MovieGateway movies;
    @Mock TheaterGateway theaters;
    @Spy ShowMapper mapper = new ShowMapperImpl();
    @InjectMocks ShowService service;

    private ShowRequest request(String language, String format) {
        ShowRequest r = new ShowRequest();
        r.setMovieId(1L); r.setTheaterId(2L); r.setShowTime(LocalDateTime.now().plusDays(1));
        r.setPrice(new BigDecimal("200")); r.setScreenNo(1); r.setLanguage(language); r.setFormat(format);
        return r;
    }

    private void stubGateways() {
        when(movies.getMovie(1L)).thenReturn(new MovieDto(1L, "Pushpa 2", "Telugu", "Action", 200, 8.4, "p.svg",
                List.of("Telugu", "Hindi"), List.of("2D", "3D")));
        when(theaters.getTheater(2L)).thenReturn(new TheaterDto(2L, "AMB Cinemas", "Hyderabad", "Gachibowli", 128));
    }

    @Test
    void create_setsCityFromTheater_andKeepsLanguageAndFormat() {
        stubGateways();
        when(repository.save(any(Show.class))).thenAnswer(i -> { Show s = i.getArgument(0); s.setId(9L); return s; });

        ShowResponse r = service.create(request("Hindi", "3D"));

        assertEquals("Hyderabad", r.getCity());
        assertEquals("Hindi", r.getLanguage());
        assertEquals("3D", r.getFormat());
        assertEquals("Pushpa 2", r.getMovieTitle());
    }

    @Test
    void create_withLanguageTheMovieDoesNotHave_isRejected() {
        stubGateways();
        assertThrows(BadRequestException.class, () -> service.create(request("Tamil", "2D")));
        verify(repository, never()).save(any());
    }

    @Test
    void create_withFormatTheMovieDoesNotHave_isRejected() {
        stubGateways();
        assertThrows(BadRequestException.class, () -> service.create(request("Telugu", "IMAX")));
    }

    @Test
    void availability_returnsOnlyDistinctExistingCombinations_sorted() {
        java.util.function.BiFunction<String[], Integer, Show> mk = (v, day) -> {
            Show s = new Show(); s.setLanguage(v[0]); s.setFormat(v[1]); s.setShowTime(LocalDateTime.now().plusDays(day).withHour(10)); return s; };
        when(repository.findAll(org.mockito.ArgumentMatchers.<org.springframework.data.jpa.domain.Specification<Show>>any()))
                .thenReturn(List.of(mk.apply(new String[]{"Telugu", "3D"}, 1), mk.apply(new String[]{"Telugu", "3D"}, 1),
                        mk.apply(new String[]{"Hindi", "2D"}, 0), mk.apply(new String[]{"Telugu", "2D"}, 1)));

        var result = service.availability(1L, "Chennai", null);

        assertEquals(3, result.size());                                   // duplicate collapsed, no 4DX etc. invented
        assertEquals("Hindi", result.get(0).language());                  // earliest date first
        assertTrue(result.stream().noneMatch(a -> a.format().equals("4DX")));
    }

    @Test
    void movieIdsInCity_delegatesToRepository() {
        when(repository.findMovieIdsByCity(eq("Chennai"), any(LocalDateTime.class))).thenReturn(List.of(1L, 3L));
        assertEquals(List.of(1L, 3L), service.movieIdsInCity("Chennai"));
    }
}
