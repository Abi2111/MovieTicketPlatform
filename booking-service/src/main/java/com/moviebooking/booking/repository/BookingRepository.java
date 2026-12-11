package com.moviebooking.booking.repository;

import com.moviebooking.booking.entity.Booking;
import com.moviebooking.booking.entity.BookingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    Page<Booking> findByUserId(Long userId, Pageable pageable);
    List<Booking> findByBookingStatusAndLockExpiresAtBefore(BookingStatus status, LocalDateTime time);
    List<Booking> findByBookingStatusAndReminderSentFalseAndShowTimeBetween(BookingStatus status, LocalDateTime from, LocalDateTime to);
    List<Booking> findByUserIdAndBookingStatusAndShowTimeBetweenOrderByShowTime(Long userId, BookingStatus status, LocalDateTime from, LocalDateTime to);
}
