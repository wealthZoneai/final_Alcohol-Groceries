package com.app.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.app.entity.Items;
import com.app.entity.SubCategory;

@Repository
public interface ItemsRepository extends JpaRepository<Items, Long> {
    List<Items> findBySubCategoryId(Long subCategoryId);
    List<Items> findByNameContainingIgnoreCase(String name);
    boolean existsBySubCategoryAndNameIgnoreCase(SubCategory subCategory, String name);
   // List<Items> findBySubCategoryIdAndIsFavoriteTrue(Long subCategoryId);

    //List<Items> findByIsFavoriteTrue();
}
