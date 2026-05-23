package com.tmb.coworking.review;

import com.tmb.coworking.exceptions.BadRequestException;
import com.tmb.coworking.exceptions.NotFoundException;
import com.tmb.coworking.reservation.ReservationEntity;
import com.tmb.coworking.reservation.ReservationService;
import com.tmb.coworking.reservation.dto.ReservationResponseDTO;
import com.tmb.coworking.review.dto.ReviewResponseDTO;
import com.tmb.coworking.room.RoomEntity;
import com.tmb.coworking.room.RoomRepository;
import com.tmb.coworking.user.Users;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReservationService reservationService;
    private final ReviewRepository reviewRepository;
    private final RoomRepository roomRepository;

    public ReviewResponseDTO leaveAReview(
            Authentication authentication,
            ReviewEntity review,
            Long roomId

    ) {
        Users user = reservationService.getUserOnLine(authentication);
        RoomEntity room = roomRepository.findById(roomId)
                .orElseThrow(()-> new NotFoundException("Aucune salle trouvée"));

        ReviewEntity reviewEntity = new ReviewEntity();
        reviewEntity.setRating(review.getRating());
        reviewEntity.setComment(review.getComment());
        reviewEntity.setRoom(room);
        reviewEntity.setUser(user);

        ReviewEntity saveReview = reviewRepository.save(reviewEntity);
        return mapReviewToResponse(saveReview);
    }
    private ReviewResponseDTO mapReviewToResponse(ReviewEntity review) {
        return new ReviewResponseDTO(
                review.getId(),
                review.getUser().getFirstName()+" "+review.getUser().getLastName().toUpperCase(),
                review.getRoom().getName(),
                review.getRating(),
                review.getComment()
        );
    }
}
