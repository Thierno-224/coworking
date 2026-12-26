package com.tmb.coworking.room;

import com.tmb.coworking.reservation.ReservationEntity;
import com.tmb.coworking.review.ReviewEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Getter
@Setter
@Table(name = "room")
public class RoomEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le nom est obligatoire")
    @Column(unique = true)
    private String name;

    @NotBlank(message = "La description est obligatoire")
    private String description;

    @NotNull(message = "Le prix est obligatoire")
    @PositiveOrZero(message = "le prix doit etre superieur à 0")
    private Double pricePerMinutes;

    @NotNull(message = "La disponibilité est obligatoire")
    @Column(nullable = false)
    private boolean available;

    @NotBlank(message = "L'image est obligatoire")
    private String image;

    @OneToMany(mappedBy = "room")
    private List<ReservationEntity> reservationEntityList;

    @OneToMany(mappedBy = "room")
    private List<ReviewEntity> review;
}
