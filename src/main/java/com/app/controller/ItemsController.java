package com.app.controller;
 
import com.app.DTO.ItemsDTO;

import com.app.DTO.SubCategoryDTO;

import com.app.service.CategoryService;

import com.app.util.FileUploadUtility;
 
import java.util.List;
 
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import org.springframework.web.multipart.MultipartFile;
 
@RestController

@RequestMapping("/api/items")

public class ItemsController {
 
    private final CategoryService service;

    private final FileUploadUtility fileUploadUtility;
 
    public ItemsController(CategoryService service, FileUploadUtility fileUploadUtility) {

        this.service = service;

        this.fileUploadUtility = fileUploadUtility;

    }
 
    // ✅ CREATE ITEM

    @PostMapping("/createItem")

    public ResponseEntity<ItemsDTO> createItem(

            @RequestParam Long subCategoryId,

            @RequestParam("name") String name,

            @RequestParam("price") Double price,

            @RequestParam("discount") Double discount,

            @RequestParam("stock") Double stock,

            @RequestParam("description") String description,
            
            @RequestParam("minValue") Double minValue,
            
            @RequestParam("maxValue") Double maxValue,
 
            @RequestParam("stepValue") Double stepValue,
            
            @RequestParam("unitType") com.app.entity.UnitType unitType,
            @RequestParam(required=false )Double rating,
            

           // @RequestParam(value = "isFavorite", required = false, defaultValue = "false") Boolean isFavorite,

            @RequestParam(value = "file", required = false) MultipartFile file

    ) {
 
        String imageUrl = null;
 
        if (file != null && !file.isEmpty()) {

            imageUrl = fileUploadUtility.uploadFile(file, "items");

        }
 
        ItemsDTO dto = ItemsDTO.builder()

                .name(name)

                .price(price)

                .discount(discount)

                .description(description)
                
                .minValue(minValue)
                .maxValue(maxValue)
                .stepValue(stepValue)
                .unitType(unitType)
               .rating(rating)
                .imageUrl(imageUrl)
                .stock(stock)
                .build();
 
        return ResponseEntity.ok(service.createItem(subCategoryId, dto));

    }
 
    // ✅ UPDATE ITEM

    @PutMapping("/updateItem")

    public ResponseEntity<ItemsDTO> updateItem(

            @RequestParam Long ItemId,

            @RequestParam(required = false) String name,

            @RequestParam(required = false) Double price,

            @RequestParam(required = false) Double discount,

            @RequestParam(required = false) String description,
            
            @RequestParam(required = false) Double minValue,
            
            @RequestParam(required = false) Double maxValue,
 
            @RequestParam(required = false) Double stepValue,
            
            @RequestParam(required = false) com.app.entity.UnitType unitType,
            @RequestParam(required = false)  Double stock,
            @RequestParam(required=false) Double rating,

            @RequestParam(required = false) Boolean isFavorite,

            @RequestParam(value = "file", required = false) MultipartFile file

    ) {
 
        String imageUrl = null;
 
        if (file != null && !file.isEmpty()) {

            imageUrl = fileUploadUtility.uploadFile(file, "items");

        }
 
        ItemsDTO dto = ItemsDTO.builder()

                .name(name)

                .price(price)

                .discount(discount)
                .rating(rating)

                .description(description)

                .imageUrl(imageUrl)
                
                .minValue(minValue)
                
                .maxValue(maxValue)
                
                .stepValue(stepValue)
                .isFavorite(isFavorite)
                .unitType(unitType)
                .stock(stock)

                .build();
 
        return ResponseEntity.ok(service.updateItem(ItemId, dto));

    }
 
    // ✅ DELETE ITEM

    @DeleteMapping("/deleteItem")

    public ResponseEntity<String> deleteItem(@RequestParam Long id) {

        service.deleteItem(id);

        return ResponseEntity.ok("Item deleted successfully");

    }
 

 
    // ✅ GET ALL ITEMS

    @GetMapping("/getAllItems")

    public ResponseEntity<List<ItemsDTO>> getAllItems() {

        return ResponseEntity.ok(service.getAllItems());

    }
 
    // ✅ GET ITEMS BY SUBCATEGORY

    @GetMapping("/getItemsBySubCategoryId")

    public ResponseEntity<List<ItemsDTO>> getItemsBySubCategory(@RequestParam Long subCategoryId) {

        return ResponseEntity.ok(service.getItems(subCategoryId));

    }
//==================== SEARCH ITEMS BY NAME==================//
    
    @GetMapping("/searchItems")
    public ResponseEntity<List<ItemsDTO>> searchItems(@RequestParam String name) {
        List<ItemsDTO> results = service.searchItemsByName(name);
        return ResponseEntity.ok(results);
    }
   
 
 

    //==========update favorites==============
    
    @PutMapping("/setFavorite")
    public ResponseEntity<ItemsDTO> setFavorite(
            @RequestParam Long userId,
            @RequestParam Long itemId,
            @RequestParam boolean isFavorite
    ) {
        return ResponseEntity.ok(service.toggleFavorite(userId, itemId, isFavorite));
    }
 
  
//============get all favorites=======================
    
    @GetMapping("/isFavorites")
   
    public ResponseEntity<List<ItemsDTO>> getFavorites(
            @RequestParam Long userId
    ) {
        return ResponseEntity.ok(service.getFavoriteItems(userId));
    }
 
 
    @PostMapping("/upload-excel-zip")

    public ResponseEntity<String> uploadExcelWithZip(

            @RequestParam Long subCategoryId,     // ✅ MANDATORY

            @RequestParam MultipartFile excelFile,

            @RequestParam MultipartFile zipFile

    ) {

        service.importItemsFromExcelWithZip(subCategoryId, excelFile, zipFile);

        return ResponseEntity.ok("Excel + ZIP Items Uploaded Successfully");

    } 
    
 
}

 