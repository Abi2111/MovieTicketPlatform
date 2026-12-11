package com.moviebooking.show.entity;

import com.moviebooking.common.audit.Auditable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity @Table(name = "shows")
@Getter @Setter @NoArgsConstructor
public class Show extends Auditable {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long movieId;
    private Long theaterId;
    private String city;                 // denormalised from the theater (set by the service) for fast city filtering
    @Column(name = "show_language")
    private String language;             // language this particular show is played in
    @Column(name = "show_format")
    private String format;               // 2D | 3D | IMAX | 4DX
    private LocalDateTime showTime;
    private BigDecimal price;
    private Integer screenNo;
}
