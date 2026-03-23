package com.polycafe.api.controller;

import com.polycafe.api.dto.ApiResponse;
import com.polycafe.api.entity.Favorite;
import com.polycafe.api.entity.Product;
import com.polycafe.api.entity.User;
import com.polycafe.api.repository.FavoriteRepository;
import com.polycafe.api.repository.ProductRepository;
import com.polycafe.api.repository.UserRepository;
import com.polycafe.api.security.CustomUserDetails;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/favorites")
@CrossOrigin(origins = "*")
public class FavoriteController {

    private final FavoriteRepository favoriteRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public FavoriteController(FavoriteRepository favoriteRepository, ProductRepository productRepository, UserRepository userRepository) {
        this.favoriteRepository = favoriteRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/toggle/{productId}")
    @Transactional
    public ResponseEntity<ApiResponse<String>> toggleFavorite(
            @PathVariable Long productId,
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        
        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (favoriteRepository.existsByUserAndProduct(user, product)) {
            favoriteRepository.deleteByUserAndProduct(user, product);
            return ResponseEntity.ok(ApiResponse.<String>builder()
                    .success(true)
                    .message("Đã bỏ yêu thích!")
                    .data("REMOVED")
                    .build());
        } else {
            favoriteRepository.save(new Favorite(user, product));
            return ResponseEntity.ok(ApiResponse.<String>builder()
                    .success(true)
                    .message("Đã thêm vào yêu thích!")
                    .data("ADDED")
                    .build());
        }
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<Favorite>>> getMyFavorites(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        List<Favorite> favorites = favoriteRepository.findByUser(user);
        return ResponseEntity.ok(ApiResponse.<List<Favorite>>builder()
                .success(true)
                .data(favorites)
                .build());
    }
}
