package com.moviebooking.booking.service;

import com.moviebooking.booking.client.ShowGateway;
import com.moviebooking.booking.dto.BookingDtos.*;
import com.moviebooking.booking.dto.BookingResponse;
import com.moviebooking.booking.dto.ShowDto;
import com.moviebooking.booking.entity.*;
import com.moviebooking.booking.event.BookingEvent;
import com.moviebooking.booking.mapper.BookingMapper;
import com.moviebooking.booking.repository.BookingRepository;
import com.moviebooking.booking.repository.SeatInventoryRepository;
import com.moviebooking.common.dto.PageResponse;
import com.moviebooking.common.exception.BadRequestException;
import com.moviebooking.common.exception.ConflictException;
import com.moviebooking.common.exception.ResourceNotFoundException;
import com.moviebooking.common.security.AuthUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingService {
    public static final int SEATS_PER_ROW = 16;
    static final int MAX_SEATS = 10;
    static final int LOCK_MINUTES = 5;
    private static final Pattern SEAT = Pattern.compile("^([A-Z])(\\d{1,2})$");

    private final BookingRepository bookings;
    private final SeatInventoryRepository seats;
    private final ShowGateway shows;
    private final BookingMapper mapper;
    private final ApplicationEventPublisher publisher;

    // ------------------------------------------------------------------ seat map
    @Transactional(readOnly = true)
    public SeatMapResponse seatMap(Long showId) {
        ShowDto show = shows.getShow(showId);
        LocalDateTime now = LocalDateTime.now();
        Map<String, String> status = new HashMap<>();
        for (SeatInventory s : seats.findByShowId(showId)) {
            if (s.getStatus() == SeatStatus.BOOKED || (s.getLockExpiresAt() != null && s.getLockExpiresAt().isAfter(now)))
                status.put(s.getSeatNumber(), s.getStatus().name());
        }
        return new SeatMapResponse(show.getId(), show.getMovieTitle(), show.getTheaterName(), show.getScreenNo(),
                show.getShowTime(), show.getPrice(), rowLabels(show), SEATS_PER_ROW, status);
    }

    // ------------------------------------------------------------------ step 1: lock seats
    @Transactional
    public BookingResponse createBooking(AuthUser user, CreateBookingRequest req) {
        ShowDto show = shows.getShow(req.showId());
        LocalDateTime now = LocalDateTime.now();
        if (show.getShowTime().isBefore(now)) throw new BadRequestException("This show has already started");

        List<String> labels = req.seats().stream().map(s -> s.trim().toUpperCase()).distinct().sorted().toList();
        if (labels.isEmpty() || labels.size() > MAX_SEATS)
            throw new BadRequestException("You can book between 1 and " + MAX_SEATS + " seats");
        validateSeats(show, labels);

        seats.deleteExpiredLocks(show.getId(), SeatStatus.LOCKED, now);
        List<SeatInventory> taken = seats.findByShowIdAndSeatNumberIn(show.getId(), labels);
        if (!taken.isEmpty())
            throw new ConflictException("Seat(s) no longer available: " + taken.stream().map(SeatInventory::getSeatNumber).sorted().toList());

        Booking b = new Booking();
        b.setUserId(user.id());
        b.setUserEmail(user.email());
        b.setUserName(user.name());
        b.setShowId(show.getId());
        b.setMovieTitle(show.getMovieTitle());
        b.setTheaterName(show.getTheaterName());
        b.setScreenNo(show.getScreenNo());
        b.setLanguage(show.getLanguage());
        b.setFormat(show.getFormat());
        b.setShowTime(show.getShowTime());
        b.setSeatNumbers(String.join(",", labels));
        b.setTotalAmount(show.getPrice().multiply(BigDecimal.valueOf(labels.size())));
        b.setBookingStatus(BookingStatus.PENDING);
        b.setBookingDate(now);
        b.setLockExpiresAt(now.plusMinutes(LOCK_MINUTES));
        bookings.save(b);

        try {
            seats.saveAllAndFlush(labels.stream()
                    .map(l -> new SeatInventory(show.getId(), l, b.getId(), SeatStatus.LOCKED, b.getLockExpiresAt())).toList());
        } catch (DataIntegrityViolationException e) {     // another user won the race
            throw new ConflictException("One or more selected seats were just taken, please choose different seats");
        }
        log.info("Booking {} created for user {} show {} seats {}", b.getId(), user.email(), show.getId(), labels);
        return mapper.toResponse(b);
    }

    // ------------------------------------------------------------------ step 2: pay & confirm
    @Transactional
    public BookingResponse confirm(AuthUser user, Long id, PaymentRequest payment) {
        Booking b = owned(user, id);
        if (b.getBookingStatus() != BookingStatus.PENDING)
            throw new ConflictException("Booking is already " + b.getBookingStatus());
        if (b.getLockExpiresAt().isBefore(LocalDateTime.now()))
            throw new BadRequestException("Seat hold expired, please select seats again");

        seats.markStatus(b.getId(), SeatStatus.BOOKED);                    // simulated successful payment
        b = bookings.findById(id).orElseThrow();                           // reload (bulk update cleared the context)
        b.setBookingStatus(BookingStatus.CONFIRMED);
        b.setPaymentMethod(payment.method());
        b.setTransactionId("TXN" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase());
        b.setBookingDate(LocalDateTime.now());
        b.setLockExpiresAt(null);
        bookings.save(b);
        publisher.publishEvent(event(BookingEvent.Type.CONFIRMED, b));
        return mapper.toResponse(b);
    }

    // ------------------------------------------------------------------ cancel
    @Transactional
    public BookingResponse cancel(AuthUser user, Long id) {
        Booking b = owned(user, id);
        BookingStatus before = b.getBookingStatus();
        if (before == BookingStatus.CANCELLED || before == BookingStatus.EXPIRED)
            throw new ConflictException("Booking is already " + before);
        if (before == BookingStatus.CONFIRMED && !user.isAdmin() && b.getShowTime().isBefore(LocalDateTime.now().plusHours(1)))
            throw new BadRequestException("Cancellation is not allowed within 1 hour of the show");

        seats.deleteByBookingId(b.getId());
        b = bookings.findById(id).orElseThrow();
        b.setBookingStatus(BookingStatus.CANCELLED);
        bookings.save(b);
        if (before == BookingStatus.CONFIRMED) publisher.publishEvent(event(BookingEvent.Type.CANCELLED, b));
        return mapper.toResponse(b);
    }

    // ------------------------------------------------------------------ queries
    @Transactional(readOnly = true)
    public BookingResponse get(AuthUser user, Long id) { return mapper.toResponse(owned(user, id)); }

    @Transactional(readOnly = true)
    public PageResponse<BookingResponse> myBookings(AuthUser user, Pageable pageable) {
        return PageResponse.of(bookings.findByUserId(user.id(), pageable), mapper::toResponse);
    }

    @Transactional(readOnly = true)
    public PageResponse<BookingResponse> allBookings(Pageable pageable) {
        return PageResponse.of(bookings.findAll(pageable), mapper::toResponse);
    }

    /** Releases seats of unpaid bookings once the hold time is over. */
    @Scheduled(fixedDelay = 30_000)
    @Transactional
    public void expirePending() {
        for (Booking b : bookings.findByBookingStatusAndLockExpiresAtBefore(BookingStatus.PENDING, LocalDateTime.now())) {
            seats.deleteByBookingId(b.getId());
            bookings.findById(b.getId()).ifPresent(x -> x.setBookingStatus(BookingStatus.EXPIRED));
            log.info("Booking {} expired, seats released", b.getId());
        }
    }

    /** The user's confirmed bookings starting within the next {@code hours} hours (used by the chatbot / reminders). */
    @Transactional(readOnly = true)
    public List<BookingResponse> upcoming(AuthUser user, int hours) {
        LocalDateTime now = LocalDateTime.now();
        return bookings.findByUserIdAndBookingStatusAndShowTimeBetweenOrderByShowTime(user.id(), BookingStatus.CONFIRMED, now, now.plusHours(Math.max(1, Math.min(hours, 24 * 14))))
                .stream().map(mapper::toResponse).toList();
    }

    /** E-mails a reminder once per booking when the show is less than 2 hours away. */
    @Scheduled(fixedDelay = 60_000)
    @Transactional
    public void sendReminders() {
        LocalDateTime now = LocalDateTime.now();
        for (Booking b : bookings.findByBookingStatusAndReminderSentFalseAndShowTimeBetween(BookingStatus.CONFIRMED, now, now.plusHours(2))) {
            b.setReminderSent(true);
            publisher.publishEvent(event(BookingEvent.Type.REMINDER, b));
            log.info("Reminder queued for booking {} ({} at {})", b.getId(), b.getMovieTitle(), b.getShowTime());
        }
    }

    // ------------------------------------------------------------------ helpers
    private List<String> rowLabels(ShowDto show) {
        int rows = (int) Math.ceil(show.getTotalSeats() / (double) SEATS_PER_ROW);
        List<String> labels = new ArrayList<>();
        for (int i = 0; i < rows; i++) labels.add(String.valueOf((char) ('A' + i)));
        return labels;
    }

    private void validateSeats(ShowDto show, List<String> labels) {
        List<String> rows = rowLabels(show);
        for (String label : labels) {
            Matcher m = SEAT.matcher(label);
            if (!m.matches() || !rows.contains(m.group(1))) throw new BadRequestException("Invalid seat " + label);
            int no = Integer.parseInt(m.group(2));
            if (no < 1 || no > SEATS_PER_ROW) throw new BadRequestException("Invalid seat " + label);
        }
    }

    private Booking owned(AuthUser user, Long id) {
        Booking b = bookings.findById(id).orElseThrow(() -> new ResourceNotFoundException("Booking not found with id " + id));
        if (!user.isAdmin() && !b.getUserId().equals(user.id())) throw new AccessDeniedException("Not your booking");
        return b;
    }

    private static String variant(Booking b) {
        return (b.getLanguage() == null ? "" : b.getLanguage()) + (b.getFormat() == null ? "" : " • " + b.getFormat());
    }

    private BookingEvent event(BookingEvent.Type type, Booking b) {
        return new BookingEvent(type, b.getId(), b.getUserEmail(), b.getUserName(), b.getMovieTitle(),
                b.getTheaterName(), b.getShowTime(), b.getSeatNumbers(), b.getTotalAmount(), variant(b));
    }
}
