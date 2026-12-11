package com.moviebooking.show.repository;

import com.moviebooking.show.entity.Show;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ShowRepository extends JpaRepository<Show, Long>, JpaSpecificationExecutor<Show> {
    @Query("select distinct s.movieId from Show s where lower(s.city) = lower(:city) and s.showTime >= :from")
    List<Long> findMovieIdsByCity(@Param("city") String city, @Param("from") LocalDateTime from);
}
