package com.moviebooking.movie;

import com.moviebooking.common.exception.ResourceNotFoundException;
import com.moviebooking.movie.dto.MovieRequest;
import com.moviebooking.movie.dto.MovieResponse;
import com.moviebooking.movie.entity.Movie;
import com.moviebooking.movie.mapper.MovieMapper;
import com.moviebooking.movie.mapper.MovieMapperImpl;
import com.moviebooking.movie.repository.MovieRepository;
import com.moviebooking.movie.service.MovieService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {
    @Mock MovieRepository repository;
    @Spy MovieMapper mapper = new MovieMapperImpl();
    @InjectMocks MovieService service;

    private MovieRequest request() {
        return new MovieRequest("Test Movie", "Telugu", "Action", 150, 8.0, LocalDate.of(2025, 1, 1), "x.svg", "desc", List.of("Telugu", "Hindi"), List.of("2D", "3D"));
    }

    @Test
    void create_savesAndReturnsMovie() {
        when(repository.save(any(Movie.class))).thenAnswer(i -> { Movie m = i.getArgument(0); m.setId(1L); return m; });
        MovieResponse r = service.create(request());
        assertEquals(1L, r.getId());
        assertEquals("Test Movie", r.getTitle());
        assertEquals(List.of("Telugu", "Hindi"), r.getLanguages());
        assertEquals(List.of("2D", "3D"), r.getFormats());
    }

    @Test
    void get_unknownId_throwsNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.get(99L));
    }

    @Test
    void update_changesFields() {
        Movie existing = new Movie();
        existing.setId(5L); existing.setTitle("Old");
        when(repository.findById(5L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Movie.class))).thenAnswer(i -> i.getArgument(0));
        MovieResponse r = service.update(5L, request());
        assertEquals("Test Movie", r.getTitle());
        assertEquals(5L, r.getId());
    }

    @Test
    void delete_removesMovie() {
        Movie existing = new Movie();
        when(repository.findById(3L)).thenReturn(Optional.of(existing));
        service.delete(3L);
        verify(repository).delete(existing);
    }
}
