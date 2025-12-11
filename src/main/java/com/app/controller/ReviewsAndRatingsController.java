package com.app.controller;


import com.app.DTO.ReviewsAndRatingsDTO;

import com.app.service.ReviewsAndRatingsService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController

@RequestMapping("/api/reviews")



public class ReviewsAndRatingsController {
 
    private final ReviewsAndRatingsService service;
 
    public ReviewsAndRatingsController(ReviewsAndRatingsService service) {

        this.service = service;

    }
 
    // ✅ Add review to an item

    @PostMapping("/addReview")

    public ResponseEntity<ReviewsAndRatingsDTO> addReview(@RequestParam Long itemId, @RequestBody ReviewsAndRatingsDTO dto) {

        return ResponseEntity.ok(service.addReview(itemId, dto));

    }
 
    // ✅ Get all reviews for an item

    @GetMapping("/getAllReviewsByItemId")

    public ResponseEntity<List<ReviewsAndRatingsDTO>> getReviews(@RequestParam Long itemId) {

        return ResponseEntity.ok(service.getReviewsByItem(itemId));

    }
 
    // ✅ Update review

    @PutMapping("/updateReview")

    public ResponseEntity<ReviewsAndRatingsDTO> updateReview(@RequestParam Long reviewId, @RequestBody ReviewsAndRatingsDTO dto) {

        return ResponseEntity.ok(service.updateReview(reviewId, dto));

    }
 
    // ✅ Delete review

    @DeleteMapping("/deleteReview")

    public ResponseEntity<String> deleteReview(@RequestParam Long reviewId) {

        service.deleteReview(reviewId);

        return ResponseEntity.ok("Review deleted successfully");

    }

}
//@RestController
//@RequestMapping("/api/reviews")
//
//public class ReviewsAndRatingsController {
//
//    private final ReviewsAndRatingsService service;
//
//    public ReviewsAndRatingsController(ReviewsAndRatingsService service) {
//        this.service = service;
//    }
//
//    // ✅ Add review to an item
//    @PostMapping("/{itemId}")
//    public ResponseEntity<ReviewsAndRatingsDTO> addReview(@PathVariable Long itemId, @RequestBody ReviewsAndRatingsDTO dto) {
//        return ResponseEntity.ok(service.addReview(itemId, dto));
//    }
//
//    // ✅ Get all reviews for an item
//    @GetMapping("/{itemId}")
//    public ResponseEntity<List<ReviewsAndRatingsDTO>> getReviews(@PathVariable Long itemId) {
//        return ResponseEntity.ok(service.getReviewsByItem(itemId));
//    }
//
//    // ✅ Update review
//    @PutMapping("/{reviewId}")
//    public ResponseEntity<ReviewsAndRatingsDTO> updateReview(@PathVariable Long reviewId, @RequestBody ReviewsAndRatingsDTO dto) {
//        return ResponseEntity.ok(service.updateReview(reviewId, dto));
//    }
//
//    // ✅ Delete review
//    @DeleteMapping("/{reviewId}")
//    public ResponseEntity<String> deleteReview(@PathVariable Long reviewId) {
//        service.deleteReview(reviewId);
//        return ResponseEntity.ok("Review deleted successfully");
//    }
//}
