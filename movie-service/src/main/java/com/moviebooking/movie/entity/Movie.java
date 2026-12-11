package com.moviebooking.movie.entity;

import com.moviebooking.common.audit.Auditable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity @Table(name = "movies")
@Getter @Setter @NoArgsConstructor
public class Movie extends Auditable {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String language;
    private String genre;
    private String languages;          // comma separated: languages the movie is available in (Telugu,Hindi,Tamil)
    private String formats;            // comma separated: 2D,3D,IMAX,4DX
    private Integer duration;          // minutes
    private Double rating;             // out of 10
    private LocalDate releaseDate;
    private String posterUrl;          // file name under frontend/src/assets/posters
    @Column(length = 2000)
    private String description;
}
