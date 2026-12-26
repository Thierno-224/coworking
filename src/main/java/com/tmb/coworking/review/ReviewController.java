package com.tmb.coworking.review;

import com.tmb.coworking.review.dto.ReviewResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/review")
public class ReviewController {
    private final ReviewService reviewService;

    @PostMapping("/{roomId}")
    public ResponseEntity<ReviewResponseDTO> leaveAReview(
            Authentication authentication,
            @jakarta.validation.Valid @RequestBody ReviewEntity review,
            @PathVariable Long roomId
    ) {
        return new ResponseEntity<>(reviewService.leaveAReview(authentication, review, roomId),
                HttpStatus.CREATED);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteMyReview(Authentication authentication,@PathVariable Long id) {
        reviewService.deleteMyReview(authentication, id);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @GetMapping()
    public ResponseEntity<List<ReviewResponseDTO>> getMyReview(Authentication authentication) {
        return new ResponseEntity<>(reviewService.getMyReviews(authentication),
                HttpStatus.OK);
    }
}
