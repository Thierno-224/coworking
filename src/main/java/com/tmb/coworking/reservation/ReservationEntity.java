package com.tmb.coworking.reservation;

import com.tmb.coworking.room.RoomEntity;
import com.tmb.coworking.user.Users;
import jakarta.persistence.*;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.security.core.userdetails.User;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "reservation")
public class ReservationEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, updatable = false)
    private String reference;

    @NotNull(message = "La date de debut est obligatoire")
    @FutureOrPresent
    private LocalDateTime startTime;

    @NotNull(message = "La date de fin est obligatoire")
    @Future
    private LocalDateTime endTime;

    @Enumerated(EnumType.STRING)
    private ReservationStatus status;

    private double totalPrice;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private Users user;

    @ManyToOne
    @JoinColumn(name = "room_id")
    private RoomEntity room;
}
