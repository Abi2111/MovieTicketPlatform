package com.moviebooking.theater.config;

import com.moviebooking.theater.entity.Theater;
import com.moviebooking.theater.repository.TheaterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Seed data – theater IDs 1..15 in this order (show-service seeds shows against these IDs and city names;
 * keep both lists in sync). Names/addresses are dummy values.
 */
@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {
    private final TheaterRepository repository;

    @Override
    public void run(String... args) {
        if (repository.count() > 0) return;
        repository.saveAll(List.of(
                t("Prasads Multiplex", "Hyderabad", "Necklace Road, Hyderabad", 112),
                t("AMB Cinemas", "Hyderabad", "Gachibowli, Hyderabad", 128),
                t("AAA Cinemas", "Hyderabad", "Ameerpet, Hyderabad", 144),
                t("PVR Nexus", "Hyderabad", "Kukatpally, Hyderabad", 160),
                t("INOX GVK", "Hyderabad", "Banjara Hills, Hyderabad", 112),
                t("PVR Orion", "Bengaluru", "Rajajinagar, Bengaluru", 144),
                t("INOX Garuda", "Bengaluru", "Magrath Road, Bengaluru", 128),
                t("Cinepolis Nexus", "Bengaluru", "Koramangala, Bengaluru", 112),
                t("Sathyam Cinemas", "Chennai", "Royapettah, Chennai", 160),
                t("PVR Grand Galada", "Chennai", "Pallavaram, Chennai", 128),
                t("AGS Cinemas", "Chennai", "OMR, Chennai", 112),
                t("PVR Phoenix", "Mumbai", "Lower Parel, Mumbai", 144),
                t("INOX Nariman Point", "Mumbai", "Nariman Point, Mumbai", 112),
                t("INOX CMR Central", "Visakhapatnam", "Maharani Peta, Visakhapatnam", 128),
                t("Varun Cinemas", "Visakhapatnam", "Dwaraka Nagar, Visakhapatnam", 112)));
    }

    private Theater t(String name, String city, String address, int seats) {
        Theater t = new Theater();
        t.setName(name); t.setCity(city); t.setAddress(address); t.setTotalSeats(seats);
        return t;
    }
}
