package com.tmb.coworking.reservation;

import com.tmb.coworking.room.RoomEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<ReservationEntity, Long> {

    Optional<ReservationEntity> findByReference(String reference);
    boolean existsByRoomAndStartTimeBeforeAndEndTimeAfter(
            RoomEntity roomId,
            LocalDateTime endTime,
            LocalDateTime startTime
    );
}
