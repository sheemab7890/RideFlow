package com.sheemab.project.uber.uberApp.entities;

import jakarta.persistence.*;
import lombok.*;
import org.locationtech.jts.geom.Point;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(indexes = {
        @Index(name = "idx_driver_vehicle_id" , columnList = "vehicleId")
})   //We create indexes to make search query faster
public class Driver {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name="user_id")
    private User user;

    private Boolean available;

    private String vehicleId;

    @Column(columnDefinition = "Geometry(Point , 4326)")
     Point current_location;

    private double ratingSum = 0.0;
    private int totalRatings = 0;

    @Transient
    public double getAverageRating() {
        if (totalRatings == 0) return 0.0;
        return ratingSum / totalRatings;
    }
}
