package com.moviebooking.theater;

import com.moviebooking.common.exception.ResourceNotFoundException;
import com.moviebooking.theater.dto.TheaterRequest;
import com.moviebooking.theater.dto.TheaterResponse;
import com.moviebooking.theater.entity.Theater;
import com.moviebooking.theater.mapper.TheaterMapper;
import com.moviebooking.theater.mapper.TheaterMapperImpl;
import com.moviebooking.theater.repository.TheaterRepository;
import com.moviebooking.theater.service.TheaterService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TheaterServiceTest {
    @Mock TheaterRepository repository;
    @Spy TheaterMapper mapper = new TheaterMapperImpl();
    @InjectMocks TheaterService service;

    @Test
    void create_returnsSavedTheater() {
        when(repository.save(any(Theater.class))).thenAnswer(i -> { Theater t = i.getArgument(0); t.setId(7L); return t; });
        TheaterResponse r = service.create(new TheaterRequest("Cine", "Hyderabad", "Addr", 112));
        assertEquals(7L, r.getId());
        assertEquals(112, r.getTotalSeats());
    }

    @Test
    void get_unknown_throwsNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.get(1L));
    }

    @Test
    void delete_removesTheater() {
        Theater t = new Theater();
        when(repository.findById(2L)).thenReturn(Optional.of(t));
        service.delete(2L);
        verify(repository).delete(t);
    }
}
