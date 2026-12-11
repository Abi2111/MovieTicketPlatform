package com.moviebooking.theater.repository;

import com.moviebooking.theater.entity.Theater;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface TheaterRepository extends JpaRepository<Theater, Long>, JpaSpecificationExecutor<Theater> {
    @Query("select distinct t.city from Theater t order by t.city")
    List<String> findCities();
}
