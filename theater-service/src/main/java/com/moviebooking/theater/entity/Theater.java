package com.moviebooking.theater.entity;

import com.moviebooking.common.audit.Auditable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity @Table(name = "theaters")
@Getter @Setter @NoArgsConstructor
public class Theater extends Auditable {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String city;
    private String address;
    private Integer totalSeats;     // seat map = 16 seats per row (totalSeats / 16 rows)
}
