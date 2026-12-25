package com.tmb.coworking.review;
import com.tmb.coworking.review.dto.ReviewResponseDTO;
import com.tmb.coworking.room.RoomEntity;
import com.tmb.coworking.user.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


public interface ReviewRepository extends JpaRepository<ReviewEntity, Long> {
   boolean existsByUserAndRoom(Users user, RoomEntity room);
   List<ReviewEntity> findByUser(Users user);
   Optional<ReviewEntity> findByIdAndUser(Long id, Users user);
}
