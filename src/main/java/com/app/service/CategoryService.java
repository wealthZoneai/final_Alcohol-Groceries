package com.app.service;
 
import java.io.File;
import java.io.FileOutputStream;
import java.util.List;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.app.DTO.CategoryDTO;
import com.app.DTO.ItemsDTO;
import com.app.DTO.SubCategoryDTO;
import com.app.entity.Category;
import com.app.entity.Items;
import com.app.entity.SubCategory;
import com.app.entity.UnitType;
import com.app.entity.User;
import com.app.exception.DuplicateResourceException;
import com.app.exception.ResourceNotFoundException;
import com.app.repository.CategoryRepository;
import com.app.repository.ItemsRepository;
import com.app.repository.SubCategoryRepository;
import com.app.repository.UserRepository;
import com.app.util.FileUploadUtility;
@Service
public class CategoryService {
 
    private final CategoryRepository categoryRepo;
    private final SubCategoryRepository subCategoryRepo;
    private final ItemsRepository itemsRepo;
   @Autowired
   private UserRepository userRepo;
 
    
    public CategoryService(CategoryRepository categoryRepo, SubCategoryRepository subCategoryRepo,
			ItemsRepository itemsRepo) {
		super();
		this.categoryRepo = categoryRepo;
		this.subCategoryRepo = subCategoryRepo;
		this.itemsRepo = itemsRepo;
		
	}
 
	
    // ------------------ CATEGORY CRUD ------------------
    @Value("${file.upload-dir}")
    private String uploadDir;
 
    @Value("${file.base-url}")
    private String baseUrl;
 
    public void importItemsFromExcelWithZip(
            Long subCategoryId,
            MultipartFile excelFile,
            MultipartFile zipFile
    ) {
 
        try {
            // ✅ 0. Validate SubCategory
            SubCategory subCategory = subCategoryRepo.findById(subCategoryId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "SubCategory not found with id: " + subCategoryId));
 
            // ✅ 1. Ensure upload folder exists
            File dir = new File(uploadDir);
            if (!dir.exists()) dir.mkdirs();
 
            // ✅ 2. Extract ZIP Images (IGNORE INNER FOLDERS)
            ZipInputStream zis = new ZipInputStream(zipFile.getInputStream());
            ZipEntry entry;
 
            while ((entry = zis.getNextEntry()) != null) {
 
                String fileName = new File(entry.getName()).getName();
                if (fileName.isBlank()) continue;
 
                File file = new File(uploadDir + fileName);
 
                FileOutputStream fos = new FileOutputStream(file);
                byte[] buffer = new byte[1024];
                int len;
 
                while ((len = zis.read(buffer)) > 0) {
                    fos.write(buffer, 0, len);
                }
 
                fos.close();
            }
            zis.close();
 
            // ✅ 3. Read Excel
            Workbook workbook = new XSSFWorkbook(excelFile.getInputStream());
            Sheet sheet = workbook.getSheetAt(0);
 
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
 
                Row row = sheet.getRow(i);
 
             
                if (row == null ||
                    row.getCell(0) == null ||
                    row.getCell(1) == null ||
                    row.getCell(2) == null ||
                    row.getCell(3) == null ||
                    row.getCell(5) == null ||
                    row.getCell(6) == null ||
                    row.getCell(7) == null ||
                    row.getCell(8) == null ||
                    row.getCell(9) == null ||                    
                    row.getCell(4) == null) {
 
                    throw new RuntimeException("❌ Excel Error: Missing required field at row " + (i + 1));
                }
                String name = row.getCell(0).getStringCellValue().trim();
                Double price = row.getCell(1).getNumericCellValue();
                Double discount = row.getCell(2).getNumericCellValue();
 
                String description = row.getCell(3).getStringCellValue().trim();
                String imageName = row.getCell(4).getStringCellValue().trim();
 
                // unit type
                String unitTypeStr = row.getCell(5).getStringCellValue().trim();
                UnitType unitType = UnitType.valueOf(unitTypeStr.toUpperCase());
 
                // reading values from Excel
                Double minValue = row.getCell(6).getNumericCellValue();
                Double maxValue = row.getCell(7).getNumericCellValue();
                Double stepValue = row.getCell(8).getNumericCellValue();
                Double stock = row.getCell(9).getNumericCellValue();
 
 
 
                // ❌ STRICT EMPTY VALUE CHECK — FAIL
                if (name.isBlank() || description.isBlank() || imageName.isBlank()) {
                    throw new RuntimeException("❌ Excel Error: Empty value found at row " + (i + 1));
                }
 
                // ✅ DUPLICATE → SKIP (NOT FAIL)
                if (itemsRepo.existsBySubCategoryAndNameIgnoreCase(subCategory, name)) {
                    System.out.println("⚠️ Duplicate skipped: " + name);
                    continue;
                }
 
                // ✅ SAVE ONLY NEW ITEMS
                Items item = Items.builder()
                        .name(name)
                        .price(price)
                        .discount(discount)
                        .description(description)
                        .imageUrl(baseUrl + imageName)
                        .subCategory(subCategory)
                        .minValue(minValue)
                        .maxValue(maxValue)
                        .stepValue(stepValue)
                        .unitType(unitType)
                        .stock(stock)
                        .build();
 
                itemsRepo.save(item);
            }
 
            workbook.close();
 
        } catch (Exception e) {
            throw new RuntimeException("Excel Upload Failed ❌ : " + e.getMessage());
        }
    }
 
 
     // ------------------ CATEGORY CRUD ------------------
    
    
 // CREATE
    public CategoryDTO createCategory(CategoryDTO dto) {

        if (categoryRepo.existsByNameIgnoreCase(dto.getName())) {
            throw new DuplicateResourceException("This category already exists.");
        }

        Category category = Category.builder()
                .name(dto.getName().trim())
                .image(dto.getImageUrl()) // Save image
                .status(dto.getStatus())
                .description(dto.getDescription())
                .build();

        Category saved = categoryRepo.save(category);

//        return CategoryDTO.builder()
//                .id(saved.getId())                   // return id
//                .name(saved.getName())               // return name
//                .imageUrl(saved.getImage())          // FIX: return saved image URL
//                .build();
        
        
        return mapCategoryDTO(saved);
    }


    

    // READ ALL
    public List<CategoryDTO> getAllCategories() {
        return categoryRepo.findAll().stream()
                .map(cat -> CategoryDTO.builder()
                        .id(cat.getId())
                        .name(cat.getName())
                        .imageUrl(cat.getImage())   // ✅ FIX ADDED
                        .status(cat.getStatus())
                        .description(cat.getDescription())
                        .build())
                .collect(Collectors.toList());
    }

   

    // READ ONE WITH DETAILS
    public CategoryDTO getCategoryDetails(Long categoryId) {
        Category category = categoryRepo.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));

        List<SubCategoryDTO> subCats = subCategoryRepo.findByCategoryId(categoryId).stream()
                .map(sub -> SubCategoryDTO.builder()
                        .id(sub.getId())
                        .name(sub.getName())
                        .imageUrl(sub.getImage())
                        .items(itemsRepo.findBySubCategoryId(sub.getId()).stream()
                                .map(this::mapItemToDTO)
                                .collect(Collectors.toList()))
                        .build())
                .collect(Collectors.toList());

        return CategoryDTO.builder()
                .id(category.getId())
                .name(category.getName())
                .imageUrl(category.getImage())
                .status(category.getStatus())
                .description(category.getDescription())
                .subCategories(subCats)
                .build();
    }
    

    // UPDATE
    public CategoryDTO updateCategory(Long id, CategoryDTO dto) {

        Category category = categoryRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

        // ✔ Update NAME only if provided
        if (dto.getName() != null && !dto.getName().trim().isEmpty()) {

            // Duplicate check only when new name is provided
            if (categoryRepo.existsByNameIgnoreCase(dto.getName())
                    && !category.getName().equalsIgnoreCase(dto.getName())) {
                throw new IllegalArgumentException("Category name already exists");
            }

            category.setName(dto.getName().trim());
        }

        // ✔ Update IMAGE only if provided
        if (dto.getImageUrl() != null && !dto.getImageUrl().trim().isEmpty()) {
            category.setImage(dto.getImageUrl().trim());
        }
        if (dto.getDescription() != null && !dto.getDescription().trim().isEmpty()) {
        	category.setDescription(dto.getDescription().trim());
        }

        if (dto.getStatus() != null) {
        	category.setStatus(dto.getStatus());
        }

        Category updated = categoryRepo.save(category);

        // ✔ Return updated details
        return CategoryDTO.builder()
                .id(updated.getId())
                .name(updated.getName())
                .imageUrl(updated.getImage())
                .status(updated.getStatus())
                .description(updated.getDescription())
                .build();
    }



    // DELETE
    public void deleteCategory(Long id) {
        Category category = categoryRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
        categoryRepo.delete(category);
    }

    // ------------------ SUBCATEGORY CRUD ------------------

    public SubCategoryDTO createSubCategory(Long categoryId, SubCategoryDTO dto) {
        Category category = categoryRepo.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId));

        if (subCategoryRepo.existsByCategoryAndNameIgnoreCase(category, dto.getName())) {
        	throw new DuplicateResourceException("This SubCategory already exists.");
        }

        SubCategory sub = SubCategory.builder()
                .name(dto.getName().trim())
               .image(dto.getImageUrl())
               .status(dto.getStatus())
               .description(dto.getDescription())
                .category(category)
                .build();

        SubCategory saved = subCategoryRepo.save(sub);
      //  return SubCategoryDTO.builder().id(saved.getId()).name(saved.getName()).build();
        return SubCategoryDTO.builder()
              .id(saved.getId())
              .name(saved.getName())
              .imageUrl(saved.getImage()) 
              .status(saved.getStatus())
              .description(saved.getDescription())
              .build();

    }
    
    //update subcategory
    public SubCategoryDTO updateSubCategory(Long id, SubCategoryDTO dto) {

        SubCategory sub = subCategoryRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SubCategory not found with id: " + id));

        // Update name only if provided
        if (dto.getName() != null && !dto.getName().trim().isEmpty()) {

            if (subCategoryRepo.existsByCategoryAndNameIgnoreCase(sub.getCategory(), dto.getName())
                    && !sub.getName().equalsIgnoreCase(dto.getName())) {
                throw new IllegalArgumentException("Another SubCategory with name '" + dto.getName() + "' already exists.");
            }

            sub.setName(dto.getName().trim());
        }

        // Update image only if provided
        if (dto.getImageUrl() != null && !dto.getImageUrl().trim().isEmpty()) {
            sub.setImage(dto.getImageUrl().trim());
        }
        
        if (dto.getDescription() != null && !dto.getDescription().trim().isEmpty()) {
            sub.setDescription(dto.getDescription().trim());
        }

        if (dto.getStatus() != null) {
            sub.setStatus(dto.getStatus());
        }

        subCategoryRepo.save(sub);

        return SubCategoryDTO.builder()
                .id(sub.getId())
                .name(sub.getName())
                .imageUrl(sub.getImage())
                .status(sub.getStatus())
                .description(sub.getDescription())
                .build();
    }




    public void deleteSubCategory(Long id) {
        SubCategory sub = subCategoryRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SubCategory not found with id: " + id));
        subCategoryRepo.delete(sub);
    }

    // ------------------ ITEMS CRUD ------------------
    public void importItemsFromExcel(Long subCategoryId, MultipartFile file) {
        try {
            Workbook workbook = new XSSFWorkbook(file.getInputStream());
            Sheet sheet = workbook.getSheetAt(0);
 
            DataFormatter formatter = new DataFormatter(); // ✅ safe for all cell types
 
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
 
                // ✅ MATCHES YOUR CURRENT EXCEL:
                // id | description | discount | image_url | is_favorite | name | price | rating | sub_category_id
 
                String description = formatter.formatCellValue(row.getCell(1));
                Double discount    = Double.parseDouble(formatter.formatCellValue(row.getCell(2)));
                String imageUrl    = formatter.formatCellValue(row.getCell(3));
                String name        = formatter.formatCellValue(row.getCell(5));
                Double price       = Double.parseDouble(formatter.formatCellValue(row.getCell(6)));
                Double rating      = Double.parseDouble(formatter.formatCellValue(row.getCell(7)));
 
                ItemsDTO dto = ItemsDTO.builder()
                        .name(name)
                        .price(price)
                        .discount(discount)
                        .description(description)
                        .imageUrl(imageUrl)   // ✅ FIXED
                        .rating(rating)
                        .build();
 
                createItem(subCategoryId, dto);
            }
 
            workbook.close();
 
        } catch (Exception e) {
            e.printStackTrace(); // ✅ show exact crash in logs
            throw new RuntimeException("Excel upload failed: " + e.getMessage());
        }
    }
 
    
    ///add bulk edit
   

    public ItemsDTO createItem(Long subCategoryId, ItemsDTO dto) {
        SubCategory sub = subCategoryRepo.findById(subCategoryId)
                .orElseThrow(() -> new ResourceNotFoundException("SubCategory not found with id: " + subCategoryId));

        if (itemsRepo.existsBySubCategoryAndNameIgnoreCase(sub, dto.getName())) {
        	throw new DuplicateResourceException("This item already exists.");
        }

        Items item = Items.builder()
                .name(dto.getName().trim())
                .price(dto.getPrice())
                .discount(dto.getDiscount())
                .description(dto.getDescription())
                .minValue(dto.getMinValue())
                .maxValue(dto.getMaxValue())
                .stepValue(dto.getStepValue())
                .unitType(dto.getUnitType())
                .imageUrl(dto.getImageUrl())
                .stock(dto.getStock())
                .subCategory(sub)
                .rating(dto.getRating())
                .build();

        Items saved = itemsRepo.save(item);
        return mapItemToDTO(saved);
    }

    public List<ItemsDTO> searchItemsByName(String name) {
        List<Items> items = itemsRepo.findByNameContainingIgnoreCase(name);
        return items.stream()
                .map(this::mapItemToDTO)
                .collect(Collectors.toList());
    }

 
    public ItemsDTO updateItem(Long id, ItemsDTO dto) {
        Items item = itemsRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with id: " + id));

        // ✅ Only update non-null and non-empty fields
        if (dto.getName() != null && !dto.getName().trim().isEmpty()) {
            item.setName(dto.getName().trim());
        }

        if (dto.getPrice() != null ) {
            item.setPrice(dto.getPrice());
        }

        if (dto.getDiscount() != null) {
            item.setDiscount(dto.getDiscount());
        }
//        if(dto.getRating() != null) {
//        	item.setRating(dto.getRating());
//        }

        if (dto.getStock() != null) {
            item.setStock(item.getStock() + dto.getStock());  // ✔ Add to existing stock
        }

        if (dto.getDescription() != null && !dto.getDescription().trim().isEmpty()) {
            item.setDescription(dto.getDescription().trim());
        }

//        if (dto.getIsFavorite() != null) {
//            item.setIsFavorite(dto.getIsFavorite());
//        }

        if (dto.getImageUrl() != null && !dto.getImageUrl().trim().isEmpty()) {
            item.setImageUrl(dto.getImageUrl().trim());
        }
        if (dto.getUnitType() != null) {
            item.setUnitType(dto.getUnitType());
        }
        if (dto.getMinValue() != null) item.setMinValue(dto.getMinValue());
        if (dto.getMaxValue() != null) item.setMaxValue(dto.getMaxValue());
        if (dto.getStepValue() != null) item.setStepValue(dto.getStepValue());
 
 
        Items updated = itemsRepo.save(item);
        return mapItemToDTO(updated);
    }

    
  



    public void deleteItem(Long id) {
        Items item = itemsRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found with id: " + id));
        itemsRepo.delete(item);
    }

    // ------------------ HELPER ------------------

    private ItemsDTO mapItemToDTO(Items i) {
        return ItemsDTO.builder()
                .id(i.getId())
                .name(i.getName())
                .price(i.getPrice())
                .discount(i.getDiscount())
                .minValue(i.getMinValue())
                .maxValue(i.getMaxValue())
                .stepValue(i.getStepValue())                
                .unitType(i.getUnitType())
                .imageUrl(i.getImageUrl())
                .rating(i.getRating())
                .stock(i.getStock())
                .description(i.getDescription())
                .build();
    }

    private CategoryDTO mapCategoryDTO(Category category) {
    	return CategoryDTO.builder()
    			.id(category.getId())
    			.name(category.getName())
    			.imageUrl(category.getImage())
    			.status(category.getStatus())
    			.description(category.getDescription())
    			.build();
    }
    
    
    public List<SubCategoryDTO> getSubCategories(Long categoryId) {
        if (!categoryRepo.existsById(categoryId)) {
            throw new ResourceNotFoundException("Category not found with id: " + categoryId);
        }
        return subCategoryRepo.findByCategoryId(categoryId).stream()
                .map(sub -> SubCategoryDTO.builder().id(sub.getId()).name(sub.getName()).status(sub.getStatus()).description(sub.getDescription()).imageUrl(sub.getImage()).build())
                .collect(Collectors.toList());
    }

    
 // GET items by subcategory ID
    public List<ItemsDTO> getItems(Long subCategoryId) {
        if (!subCategoryRepo.existsById(subCategoryId)) {
            throw new ResourceNotFoundException("SubCategory not found with id: " + subCategoryId);
        }
        return itemsRepo.findBySubCategoryId(subCategoryId).stream()
                .map(this::mapItemToDTO)
                .collect(Collectors.toList());
    }
//    public ItemsDTO setFavorite(Long itemId, Boolean isFavorite) {
//        Items item = itemsRepo.findById(itemId)
//                .orElseThrow(() -> new ResourceNotFoundException("Item not found with id: " + itemId));
// 
////        item.setIsFavorite(isFavorite);
//        Items updated = itemsRepo.save(item);
// 
//        return mapItemToDTO(updated);
//    }
 
 // GET all items
    public List<ItemsDTO> getAllItems() {
        return itemsRepo.findAll().stream()
                .map(this::mapItemToDTO)
                .collect(Collectors.toList());
    }

   
    public ItemsDTO toggleFavorite(Long userId, Long itemId, boolean isFavorite) {
    	 
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
 
        Items item = itemsRepo.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found"));
 
        if (isFavorite) {
            if (!item.getFavoriteUsers().contains(user)) {
                item.getFavoriteUsers().add(user);
            }
        } else {
            item.getFavoriteUsers().remove(user);
        }
 
        itemsRepo.save(item);
 
        return mapToDTO(item, user);
    }
 
        
        // GET FAVORITE ITEMS FOR USER
        
    public List<ItemsDTO> getFavoriteItems(Long userId) {
 
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
 
        List<Items> favItems = itemsRepo.findAll()
                .stream()
                .filter(item -> item.getFavoriteUsers().contains(user))
                .toList();
 
        return favItems.stream()
                .map(item -> mapToDTO(item, user))
                .toList();
    }
 
    private ItemsDTO mapToDTO(Items item, User user) {
        return ItemsDTO.builder()
                .id(item.getId())
                .name(item.getName())
                .price(item.getPrice())
                .discount(item.getDiscount())
              
                .rating(item.getRating())
                .imageUrl(item.getImageUrl())
                .description(item.getDescription())
                .isFavorite(item.getFavoriteUsers().contains(user))
                .maxValue(item.getMaxValue())
                .minValue(item.getMinValue())
                .stepValue(item.getStepValue())
                .unitType(item.getUnitType())
                .build();
    }
 
    



}

