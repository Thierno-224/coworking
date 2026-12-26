package com.tmb.coworking.reservation;

import com.tmb.coworking.user.Users;
import com.tmb.coworking.room.RoomEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<ReservationEntity, Long> {
    Optional<ReservationEntity> findByReferenceIgnoreCase(String reference);
    Optional<ReservationEntity> findByUserAndReference(Users user, String reference);

    @EntityGraph(attributePaths = {"room", "user"})
    List<ReservationEntity> findByUserOrderByStartTimeDesc(Users user);

    @EntityGraph(attributePaths = {"room", "user"})
    List<ReservationEntity> findAllByOrderByStartTimeDesc();

    @EntityGraph(attributePaths = {"room", "user"})
    List<ReservationEntity> findByStartTimeGreaterThanEqualAndStartTimeLessThanOrderByStartTime(
            LocalDateTime from, LocalDateTime until);

    boolean existsByUserAndRoomAndStatusAndEndTimeBefore(
            Users user, RoomEntity room, ReservationStatus status, LocalDateTime endTime);

    @Query("""
        select r from ReservationEntity r
        where r.room.id = :roomId and r.status = com.tmb.coworking.reservation.ReservationStatus.CONFIRMED
          and r.startTime < :end and r.endTime > :start
        order by r.startTime
        """)
    List<ReservationEntity> overlapping(Long roomId, LocalDateTime start, LocalDateTime end);
}
