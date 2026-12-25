package com.tmb.coworking.review;

import com.tmb.coworking.exceptions.BadRequestException;
import com.tmb.coworking.exceptions.NotFoundException;
import com.tmb.coworking.reservation.ReservationRepository;
import com.tmb.coworking.reservation.ReservationService;
import com.tmb.coworking.reservation.ReservationStatus;
import com.tmb.coworking.review.dto.ReviewResponseDTO;
import com.tmb.coworking.room.RoomEntity;
import com.tmb.coworking.room.RoomRepository;
import com.tmb.coworking.user.Users;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReservationService reservationService;
    private final ReviewRepository reviewRepository;
    private final RoomRepository roomRepository;
    private final ReservationRepository reservationRepository;

    public ReviewResponseDTO leaveAReview(
            Authentication authentication,
            ReviewEntity review,
            Long roomId

    ) {
        Users user = reservationService.getUserOnLine(authentication);
        RoomEntity room = roomRepository.findById(roomId)
                .orElseThrow(()-> new NotFoundException("Aucune salle trouvée"));

        boolean authReview = reservationRepository.existsByUserAndRoomAndStatusAndEndTimeBefore(
                user, room, ReservationStatus.CONFIRMED, LocalDateTime.now()
        );
        if (!authReview)
            throw new BadRequestException("Vous devez avoir utilisé cette salle pour donner un avis");

        boolean existsReview = reviewRepository.existsByUserAndRoom(user, room);
        if (existsReview)
            throw new BadRequestException("Vous avez dejà laissé un avis pour cette salle");

        ReviewEntity reviewEntity = new ReviewEntity();
        reviewEntity.setRating(review.getRating());
        reviewEntity.setComment(review.getComment());
        reviewEntity.setRoom(room);
        reviewEntity.setUser(user);

        ReviewEntity saveReview = reviewRepository.save(reviewEntity);
        return mapReviewToResponse(saveReview);
    }

    public List<ReviewResponseDTO> getMyReviews(Authentication authentication) {
        Users user = reservationService.getUserOnLine(authentication);
        List<ReviewEntity> review = reviewRepository.findByUser(user);
        if (review.isEmpty())
            throw new NotFoundException("Aucun avis trouvé");
        return review.stream()
                .map(this::mapReviewToResponse)
                .toList();
    }

    public void deleteMyReview(Authentication authentication, Long id) {
        Users user = reservationService.getUserOnLine(authentication);
        ReviewEntity review = reviewRepository.findByIdAndUser(id, user)
                .orElseThrow(()-> new NotFoundException("Vous n'avez pas laissé d'avis pour cette salle"));
        reviewRepository.delete(review);
    }
    private ReviewResponseDTO mapReviewToResponse(ReviewEntity review) {
        return new ReviewResponseDTO(
                review.getId(),
                review.getUser().getFirstName()+" "+review.getUser().getLastName().toUpperCase(),
                review.getRoom().getName(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt()
        );
    }
}
