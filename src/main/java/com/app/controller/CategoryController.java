package com.app.controller;

import com.app.DTO.*;
import com.app.service.CategoryService;
import com.app.util.FileUploadUtility;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

 
@RestController
@RequestMapping("/api/categories")
public class CategoryController {
 
    private final CategoryService service;
    private final FileUploadUtility fileUploadUtility;
 

    public CategoryController(CategoryService service, FileUploadUtility fileUploadUtility) {
		super();
		this.service = service;
		this.fileUploadUtility = fileUploadUtility;
	}
 
    //==================CREATE category=========================//


	@PostMapping("/createCategory")
    public ResponseEntity<CategoryDTO> createCategory(
            @RequestParam("name") String name,
            @RequestParam(value = "status", required = false, defaultValue = "false") Boolean status,
            @RequestParam("description") String description,
            @RequestParam(value = "file", required = false) MultipartFile file
    ) {

        String imageUrl = null;

        // Upload image if file exists
        if (file != null && !file.isEmpty()) {
            imageUrl = fileUploadUtility.uploadFile(file, "category");
        }

        CategoryDTO dto = CategoryDTO.builder()
                .name(name)
                .imageUrl(imageUrl)
                .status(status)
                .description(description)
                .build();

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createCategory(dto));
    }

 
    //===================== READ all categories=============================//

    @GetMapping("/getAllCategories")
   public List<CategoryDTO> getAllCategories() {
      return service.getAllCategories();
   }
 
    // ✅ READ single category with nested details

    @GetMapping("/details")
    public CategoryDTO getCategoryDetails(@RequestParam Long categoryId) {
        return service.getCategoryDetails(categoryId);
   }
 
    // ====================== UPDATE category===========================//

//  
    @PutMapping("/updateCategory")
    public ResponseEntity<CategoryDTO> updateCategory(
            @RequestParam Long id,
            @RequestParam(value = "status", required = false, defaultValue = "false") Boolean status,
            @RequestParam(value="description", required = false) String description,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) MultipartFile file
    ) {

        String imageUrl = null;

        if (file != null && !file.isEmpty()) {
            imageUrl = fileUploadUtility.uploadFile(file, "category");
        }

        CategoryDTO dto = CategoryDTO.builder()
                .name(name)
                .imageUrl(imageUrl)
                .status(status)
                .description(description)
                .build();

        return ResponseEntity.ok(service.updateCategory(id, dto));
    }

    // =================== DELETE category==============================//

    @DeleteMapping("/deleteCategory")
    public ResponseEntity<String> deleteCategory(@RequestParam Long id) {
     
      service.deleteCategory(id);
      return ResponseEntity.ok("Category deleted successfully");
  }
 
    // ===================== Subcategories under category=====================//

    @GetMapping("/getSubCategoryById")
    public List<SubCategoryDTO> getSubCategories(@RequestParam Long categoryId) {
          return service.getSubCategories(categoryId);
    }
    
    
 
}

 
