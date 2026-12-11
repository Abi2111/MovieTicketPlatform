package com.moviebooking.movie.repository;

import com.moviebooking.movie.entity.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, Long>, JpaSpecificationExecutor<Movie> {
    @Query("select distinct m.genre from Movie m order by m.genre")
    List<String> findGenres();

    @Query("select m.languages from Movie m")
    List<String> findAllLanguageCsv();

    @Query("select m.formats from Movie m")
    List<String> findAllFormatCsv();
}
