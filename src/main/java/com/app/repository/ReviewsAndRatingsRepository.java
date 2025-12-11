package com.app.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.app.entity.ReviewsAndRatings;

import java.util.List;
@Repository
public interface ReviewsAndRatingsRepository extends JpaRepository<ReviewsAndRatings, Long> {
    List<ReviewsAndRatings> findByItemId(Long itemId);
}
