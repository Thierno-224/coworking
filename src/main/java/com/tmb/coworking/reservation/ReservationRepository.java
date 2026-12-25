package com.tmb.coworking.reservation;
import com.tmb.coworking.room.RoomEntity;
import com.tmb.coworking.user.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<ReservationEntity, Long> {

    Optional<ReservationEntity> findByReference(String reference);
    boolean existsByRoomAndStartTimeBeforeAndEndTimeAfter(
            RoomEntity roomId,
            LocalDateTime endTime,
            LocalDateTime startTime
    );
    List<ReservationEntity> findByUser(Users user);
    Optional<ReservationEntity> findByUserAndReference(Users user, String reference);
    boolean existsByUserAndRoomAndStatusAndEndTimeBefore(Users user,
                                                         RoomEntity room,
                                                         ReservationStatus status,
                                                         LocalDateTime endTime);

    List<ReservationEntity> findByStartTimeBetweenAndRoomOrderByStartTimeAsc(
            LocalDateTime startOfDay,
            LocalDateTime endOfDay,
            RoomEntity room
    );

    List<ReservationEntity> findByStartTimeBetweenOrderByStartTimeAsc(
            LocalDateTime startOfDay,
            LocalDateTime endOfDay
    );

}

