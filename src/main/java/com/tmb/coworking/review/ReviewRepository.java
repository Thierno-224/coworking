package com.tmb.coworking.review;

import com.tmb.coworking.user.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReviewRepository extends JpaRepository<ReviewEntity, Long> {
   // Optional<ReviewEntity> findByUserAndReference(Users user, String ref);
}
