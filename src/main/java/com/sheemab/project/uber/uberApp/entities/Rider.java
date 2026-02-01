package com.sheemab.project.uber.uberApp.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class Rider {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name="user_id")
    private User user;

    private double ratingSum = 0.0;
    private int totalRatings = 0;

    @Transient
    public double getAverageRating() {
        if (totalRatings == 0) return 0.0;
        return ratingSum / totalRatings;
    }
}
