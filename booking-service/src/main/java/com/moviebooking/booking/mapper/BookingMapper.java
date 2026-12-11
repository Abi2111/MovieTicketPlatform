package com.moviebooking.booking.mapper;

import com.moviebooking.booking.dto.BookingResponse;
import com.moviebooking.booking.entity.Booking;
import com.moviebooking.booking.entity.BookingStatus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Mapper(componentModel = "spring")
public interface BookingMapper {

    @Mapping(target = "seats", expression = "java(splitSeats(booking.getSeatNumbers()))")
    @Mapping(target = "lockSecondsLeft", expression = "java(secondsLeft(booking))")
    BookingResponse toResponse(Booking booking);

    default long secondsLeft(Booking b) {
        if (b.getBookingStatus() != BookingStatus.PENDING || b.getLockExpiresAt() == null) return 0;
        return Math.max(0, Duration.between(LocalDateTime.now(), b.getLockExpiresAt()).getSeconds());
    }

    default List<String> splitSeats(String seatNumbers) {
        return seatNumbers == null || seatNumbers.isBlank() ? List.of() : Arrays.asList(seatNumbers.split(","));
    }
}
