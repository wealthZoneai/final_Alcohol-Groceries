package com.app.service;

import com.app.DTO.ReviewsAndRatingsDTO;
import com.app.entity.Items;
import com.app.entity.ReviewsAndRatings;
import com.app.exception.ResourceNotFoundException;
import com.app.repository.ItemsRepository;

import com.app.repository.ReviewsAndRatingsRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReviewsAndRatingsService {

    private final ReviewsAndRatingsRepository reviewRepo;
    private final ItemsRepository itemsRepo;

    public ReviewsAndRatingsService(ReviewsAndRatingsRepository reviewRepo, ItemsRepository itemsRepo) {
        this.reviewRepo = reviewRepo;
        this.itemsRepo = itemsRepo;
    }

    // ✅ Add a new review
    public ReviewsAndRatingsDTO addReview(Long itemId, ReviewsAndRatingsDTO dto) {
        Items item = itemsRepo.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with id: " + itemId));

        ReviewsAndRatings review = ReviewsAndRatings.builder()
                .username(dto.getUsername())
                .comment(dto.getComment())
                .rating(dto.getRating())
                .item(item)
                .build();

        ReviewsAndRatings saved = reviewRepo.save(review);

        // Update average rating
        updateItemAverageRating(itemId);

        return mapToDTO(saved);
    }

    // ✅ Get all reviews for an item
    public List<ReviewsAndRatingsDTO> getReviewsByItem(Long itemId) {
        return reviewRepo.findByItemId(itemId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // ✅ Delete a review
    public void deleteReview(Long reviewId) {
    	ReviewsAndRatings review = reviewRepo.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + reviewId));

        Long itemId = review.getItem().getId();
        reviewRepo.delete(review);

        // Update average rating
        updateItemAverageRating(itemId);
    }

    // ✅ Update a review
    public ReviewsAndRatingsDTO updateReview(Long reviewId, ReviewsAndRatingsDTO dto) {
    	ReviewsAndRatings review = reviewRepo.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with id: " + reviewId));

        review.setComment(dto.getComment());
        review.setRating(dto.getRating());
        reviewRepo.save(review);

        updateItemAverageRating(review.getItem().getId());

        return mapToDTO(review);
    }

    // 🧮 Helper: Update average rating for item
    private void updateItemAverageRating(Long itemId) {
        List<ReviewsAndRatings> reviews = reviewRepo.findByItemId(itemId);
        double avg = reviews.stream()
                .mapToDouble(ReviewsAndRatings::getRating)
                .average()
                .orElse(0.0);

        Items item = itemsRepo.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with id: " + itemId));

//        item.setRating(Math.round(avg * 10.0) / 10.0); // round to 1 decimal place
        itemsRepo.save(item);
    }

    private ReviewsAndRatingsDTO mapToDTO(ReviewsAndRatings review) {
        return ReviewsAndRatingsDTO.builder()
                .id(review.getId())
                .username(review.getUsername())
                .comment(review.getComment())
                .rating(review.getRating())
                .build();
    }
}
