package com.app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.app.DTO.UserProfileDto;
import com.app.entity.Order;
import com.app.entity.Order.OrderStatus;
import com.app.repository.OrderRepository;
import com.app.service.OrderService;
import com.app.service.UserProfileService;
import com.app.util.FileUploadUtility;

@RestController
@RequestMapping("/api/profile")
public class UserProfileController {

    @Autowired
    private UserProfileService profileService;
    @Autowired
    private  FileUploadUtility fileUploadUtility;

    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private OrderService orderService;
       
        // ================= CREATE PROFILE (FORM-DATA) =================
        @PostMapping("/createProfile")
        public ResponseEntity<UserProfileDto> createProfile(
                @RequestParam Long userId,
                @RequestParam String firstName,
                @RequestParam String lastName,
                @RequestParam String phoneNumber,
                @RequestParam String email,
                @RequestParam String location,
                @RequestParam(value = "file", required = false) MultipartFile file
        ) {

            String profileImgUrl = null;
            if (file != null && !file.isEmpty()) {
                profileImgUrl = fileUploadUtility.uploadFile(file, "profile");
            }

            UserProfileDto dto = UserProfileDto.builder()
                    .firstName(firstName)
                    .lastName(lastName)
                    .phoneNumber(phoneNumber)
                    .email(email)
                    .location(location)
                    .profileImg(profileImgUrl)
                    .build();

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(profileService.createProfile(userId, dto));
        }

        // ================= UPDATE PROFILE (FORM-DATA) =================
        @PutMapping("/updateProfile")
        public ResponseEntity<UserProfileDto> updateProfile(
                @RequestParam Long userId,
                @RequestParam(required = false) String firstName,
                @RequestParam(required = false) String lastName,
                @RequestParam(required = false) String phoneNumber,
                @RequestParam(required = false) String email,
                @RequestParam(required = false) String location,
                @RequestParam(value = "file", required = false) MultipartFile file
        ) {

            String profileImgUrl = null;
            if (file != null && !file.isEmpty()) {
                profileImgUrl = fileUploadUtility.uploadFile(file, "profile");
            }

            UserProfileDto dto = UserProfileDto.builder()
                    .firstName(firstName)
                    .lastName(lastName)
                    .phoneNumber(phoneNumber)
                    .email(email)
                    .location(location)
                    .profileImg(profileImgUrl)
                    .build();

            return ResponseEntity.ok(profileService.updateProfile(userId, dto));
        }
        
        
     // GET PROFILE
        @GetMapping("/getProfile")
        public ResponseEntity<UserProfileDto> getProfile(@RequestParam Long userId) {
            return ResponseEntity.ok(profileService.getProfile(userId));
        }
    //============DELETE PROFILE=============================
    
    @DeleteMapping("/deleteProfile")
    public ResponseEntity<String> deleteProfile(@RequestParam Long userId) {
     
    	profileService.deleteProfile(userId);
      return ResponseEntity.ok(" deleted successfully");
  }
    
 // Get latest order
    @GetMapping("/currentorder/{userId}")
    public ResponseEntity<?> getCurrentOrder(@PathVariable Long userId) {
        Order latestOrder = orderRepository.findTopByUserIdOrderByOrderDateDesc(userId);
        if (latestOrder == null) {
            return ResponseEntity.ok("No orders found for user");
        }
        return ResponseEntity.ok(latestOrder);
    }
 
    // Get all orders
    @GetMapping("/allorders/{userId}")
    public ResponseEntity<?> getAllOrders(@PathVariable Long userId) {
        return ResponseEntity.ok(orderRepository.findByUserIdOrderByOrderDateDesc(userId));
    }
    @GetMapping("/orders/by-status")
    public ResponseEntity<?> getOrdersByStatus(@RequestParam String status) {

        try {
            OrderStatus orderStatus = OrderStatus.valueOf(status.toUpperCase());
            return ResponseEntity.ok(orderService.getOrdersByStatus(orderStatus));
        }
        catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid status. Valid values: " +
                java.util.Arrays.toString(OrderStatus.values()));
        }

    }
    
    @PutMapping("/setStatus")
    public ResponseEntity<?> setStatus(
            @RequestParam Long orderId,
            @RequestParam OrderStatus status) {

        Order updated = orderService.updateOrderStatus(orderId, status);
        return ResponseEntity.ok("Order status updated to: " + updated.getStatus());
    }
    
}
 
 

