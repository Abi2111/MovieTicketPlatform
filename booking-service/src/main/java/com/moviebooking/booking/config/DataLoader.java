package com.moviebooking.booking.config;

import com.moviebooking.booking.entity.SeatInventory;
import com.moviebooking.booking.entity.SeatStatus;
import com.moviebooking.booking.repository.SeatInventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.*;

/** Pre-marks some random seats as BOOKED for the seeded shows (IDs 1..980) so the seat map looks realistic. */
@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {
    private final SeatInventoryRepository seats;

    @Override
    public void run(String... args) {
        if (seats.count() > 0) return;
        Random random = new Random(42);
        List<SeatInventory> batch = new ArrayList<>();
        for (long showId = 1; showId <= 980; showId++) {
            Set<String> picked = new TreeSet<>();
            int count = 6 + random.nextInt(14);
            while (picked.size() < count) {
                char row = (char) ('A' + random.nextInt(7));      // rows A..G exist in every theater
                picked.add(row + String.valueOf(1 + random.nextInt(16)));
            }
            for (String seat : picked) batch.add(new SeatInventory(showId, seat, null, SeatStatus.BOOKED, null));
        }
        seats.saveAll(batch);
    }
}
