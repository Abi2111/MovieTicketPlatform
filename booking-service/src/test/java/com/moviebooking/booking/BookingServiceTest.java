package com.moviebooking.booking;

import com.moviebooking.booking.client.ShowGateway;
import com.moviebooking.booking.dto.BookingDtos.CreateBookingRequest;
import com.moviebooking.booking.dto.BookingDtos.PaymentRequest;
import com.moviebooking.booking.dto.BookingResponse;
import com.moviebooking.booking.dto.ShowDto;
import com.moviebooking.booking.entity.*;
import com.moviebooking.booking.event.BookingEvent;
import com.moviebooking.booking.mapper.BookingMapper;
import com.moviebooking.booking.mapper.BookingMapperImpl;
import com.moviebooking.booking.repository.BookingRepository;
import com.moviebooking.booking.repository.SeatInventoryRepository;
import com.moviebooking.booking.service.BookingService;
import com.moviebooking.common.exception.BadRequestException;
import com.moviebooking.common.exception.ConflictException;
import com.moviebooking.common.security.AuthUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {
    @Mock BookingRepository bookings;
    @Mock SeatInventoryRepository seats;
    @Mock ShowGateway shows;
    @Mock ApplicationEventPublisher publisher;
    @Spy BookingMapper mapper = new BookingMapperImpl();
    @InjectMocks BookingService service;

    private final AuthUser user = new AuthUser(2L, "user@movies.com", "Test User", List.of("ROLE_USER"));

    private ShowDto show() {
        return new ShowDto(1L, 1L, "Pushpa 2", 1L, "AMB Cinemas", 112, LocalDateTime.now().plusDays(1), new BigDecimal("200"), 1, "Telugu", "3D", "Hyderabad");
    }

    private Booking pending(LocalDateTime lockUntil, Long userId) {
        Booking b = new Booking();
        b.setId(5L); b.setUserId(userId); b.setUserEmail("user@movies.com"); b.setUserName("Test User");
        b.setShowId(1L); b.setSeatNumbers("A1,A2"); b.setTotalAmount(new BigDecimal("400"));
        b.setShowTime(LocalDateTime.now().plusDays(1)); b.setMovieTitle("Pushpa 2"); b.setTheaterName("AMB");
        b.setBookingStatus(BookingStatus.PENDING); b.setLockExpiresAt(lockUntil);
        return b;
    }

    @Test
    void createBooking_locksSeats_andCalculatesAmount() {
        when(shows.getShow(1L)).thenReturn(show());
        when(seats.findByShowIdAndSeatNumberIn(eq(1L), anyCollection())).thenReturn(List.of());
        when(bookings.save(any(Booking.class))).thenAnswer(i -> { Booking b = i.getArgument(0); b.setId(10L); return b; });

        BookingResponse r = service.createBooking(user, new CreateBookingRequest(1L, List.of("a2", "A1")));

        assertEquals(List.of("A1", "A2"), r.getSeats());
        assertEquals(new BigDecimal("400"), r.getTotalAmount());
        assertEquals(BookingStatus.PENDING, r.getBookingStatus());
        assertEquals("Telugu", r.getLanguage());
        assertEquals("3D", r.getFormat());
        verify(seats).saveAllAndFlush(anyList());
    }

    @Test
    void createBooking_whenSeatTaken_throwsConflict() {
        when(shows.getShow(1L)).thenReturn(show());
        when(seats.findByShowIdAndSeatNumberIn(eq(1L), anyCollection()))
                .thenReturn(List.of(new SeatInventory(1L, "A1", 3L, SeatStatus.BOOKED, null)));
        assertThrows(ConflictException.class, () -> service.createBooking(user, new CreateBookingRequest(1L, List.of("A1"))));
        verify(bookings, never()).save(any());
    }

    @Test
    void createBooking_withInvalidSeat_throwsBadRequest() {
        when(shows.getShow(1L)).thenReturn(show());
        assertThrows(BadRequestException.class, () -> service.createBooking(user, new CreateBookingRequest(1L, List.of("Z9"))));
        assertThrows(BadRequestException.class, () -> service.createBooking(user, new CreateBookingRequest(1L, List.of("A17"))));
    }

    @Test
    void confirm_marksSeatsBooked_andPublishesEvent() {
        when(bookings.findById(5L)).thenReturn(Optional.of(pending(LocalDateTime.now().plusMinutes(3), 2L)));
        when(bookings.save(any(Booking.class))).thenAnswer(i -> i.getArgument(0));

        BookingResponse r = service.confirm(user, 5L, new PaymentRequest("UPI"));

        assertEquals(BookingStatus.CONFIRMED, r.getBookingStatus());
        assertNotNull(r.getTransactionId());
        verify(seats).markStatus(5L, SeatStatus.BOOKED);
        verify(publisher).publishEvent(any(BookingEvent.class));
    }

    @Test
    void confirm_afterLockExpired_throwsBadRequest() {
        when(bookings.findById(5L)).thenReturn(Optional.of(pending(LocalDateTime.now().minusMinutes(1), 2L)));
        assertThrows(BadRequestException.class, () -> service.confirm(user, 5L, new PaymentRequest("UPI")));
    }

    @Test
    void cancel_someoneElsesBooking_isDenied() {
        when(bookings.findById(5L)).thenReturn(Optional.of(pending(LocalDateTime.now().plusMinutes(3), 99L)));
        assertThrows(AccessDeniedException.class, () -> service.cancel(user, 5L));
    }

    @Test
    void cancel_ownPendingBooking_releasesSeats() {
        when(bookings.findById(5L)).thenReturn(Optional.of(pending(LocalDateTime.now().plusMinutes(3), 2L)));
        when(bookings.save(any(Booking.class))).thenAnswer(i -> i.getArgument(0));
        BookingResponse r = service.cancel(user, 5L);
        assertEquals(BookingStatus.CANCELLED, r.getBookingStatus());
        verify(seats).deleteByBookingId(5L);
        verify(publisher, never()).publishEvent(any(BookingEvent.class));
    }
}
