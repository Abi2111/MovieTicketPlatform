package com.moviebooking.booking.repository;

import com.moviebooking.booking.entity.SeatInventory;
import com.moviebooking.booking.entity.SeatStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface SeatInventoryRepository extends JpaRepository<SeatInventory, Long> {
    List<SeatInventory> findByShowId(Long showId);
    List<SeatInventory> findByShowIdAndSeatNumberIn(Long showId, Collection<String> seatNumbers);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from SeatInventory s where s.showId = :showId and s.status = :status and s.lockExpiresAt < :now")
    int deleteExpiredLocks(@Param("showId") Long showId, @Param("status") SeatStatus status, @Param("now") LocalDateTime now);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from SeatInventory s where s.bookingId = :bookingId")
    void deleteByBookingId(@Param("bookingId") Long bookingId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update SeatInventory s set s.status = :status, s.lockExpiresAt = null where s.bookingId = :bookingId")
    void markStatus(@Param("bookingId") Long bookingId, @Param("status") SeatStatus status);
}
