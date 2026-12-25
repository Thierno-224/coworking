package com.tmb.coworking.user;
import com.tmb.coworking.reservation.ReservationEntity;
import com.tmb.coworking.review.ReviewEntity;
import com.tmb.coworking.room.RoomEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;


@Entity
@Getter
@Setter
@Table(name = "users")
public class Users {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le Prenom est obligatoire")
    private String firstName;

    @NotBlank(message = "Le Nom est obligatoire")
    private String lastName;

    @NotBlank(message = "Veuillez entrez votre email")
    @Email(message = "Email invalide")
    @Column(nullable = false, unique = true)
    private String username;

    @NotBlank(message = "Veuillez entrez votre mot de passe")
    @Size(min = 8, message = "Le mot de passe doit contenir au moins 8 caractère")
    private String password;

    private String role;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "user")
    private List<ReservationEntity> reservationEntityList;

    @OneToMany(mappedBy = "user")
    private List<ReviewEntity> review;

}
