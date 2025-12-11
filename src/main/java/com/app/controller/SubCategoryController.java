package com.app.controller;

import com.app.DTO.CategoryDTO;
import com.app.DTO.SubCategoryDTO;
import com.app.service.CategoryService;
import com.app.util.FileUploadUtility;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

 
@RestController

@RequestMapping("/api/subcategories")



public class SubCategoryController {
 
    private final CategoryService service;
 
    private final FileUploadUtility fileUploadUtility;

   
    public SubCategoryController(CategoryService service, FileUploadUtility fileUploadUtility) {
        this.service = service;
        this.fileUploadUtility = fileUploadUtility;
    }

    // ============= CREATE SUBCATEGORY (FORM-DATA) ============= //
    @PostMapping("/createSubCategory")
    public ResponseEntity<SubCategoryDTO> createSubCategory(
            @RequestParam Long categoryId,
            @RequestParam("name") String name,
            @RequestParam(value = "status", required = false, defaultValue = "false") Boolean status,
            @RequestParam("description") String description,
            @RequestParam(value = "file", required = false) MultipartFile file
    ) {

        String imageUrl = null;

        // Upload image if provided
        if (file != null && !file.isEmpty()) {
            imageUrl = fileUploadUtility.uploadFile(file, "subcategory");
        }

        SubCategoryDTO dto = SubCategoryDTO.builder()
                .name(name)
                .imageUrl(imageUrl)
                .status(status)
                .description(description)
                .build();

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createSubCategory(categoryId, dto));
    }

 //==============update subcategory===============
    @PutMapping("/updateSubcategory")
    public ResponseEntity<?> updateSubcategory(
            @RequestParam Long subcategoryId,
            @RequestParam(required = false) String name,
            @RequestParam(value = "status", required = false, defaultValue = "false") Boolean status,
            @RequestParam(value="description" ,required = false) String description,
            @RequestParam(required = false) MultipartFile file) {
    	

            String imageUrl = null;

            if (file != null && !file.isEmpty()) {
                imageUrl = fileUploadUtility.uploadFile(file, "category");
            }

            SubCategoryDTO dto = SubCategoryDTO.builder()
                    .name(name)
                    .imageUrl(imageUrl)
                    .description(description)
                    .status(status)
                    .build();

            return ResponseEntity.ok(service.updateSubCategory(subcategoryId, dto));
        
    }

    

 
    @DeleteMapping("/deleteCategory")

    public ResponseEntity<String> deleteSubCategory(@RequestParam Long id) {

        service.deleteSubCategory(id);

        return ResponseEntity.ok("SubCategory deleted successfully");

    }

}

 

