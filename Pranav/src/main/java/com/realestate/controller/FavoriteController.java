package com.realestate.controller;

import com.realestate.entity.Favorite;
import com.realestate.entity.Property;
import com.realestate.service.FavoriteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
@SecurityRequirement(name = "bearer-key")
@PreAuthorize("hasRole('BUYER')")
@Tag(name = "Favorites", description = "Favorite properties management APIs")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    @Operation(summary = "Add property to favorites", 
               description = "Buyers can add properties to their favorites list")
    @PostMapping("/{propertyId}")
    public ResponseEntity<Favorite> addToFavorites(@PathVariable Long propertyId) {
        Favorite favorite = favoriteService.addToFavorites(propertyId);
        return ResponseEntity.ok(favorite);
    }

    @Operation(summary = "Remove property from favorites", 
               description = "Buyers can remove properties from their favorites list")
    @DeleteMapping("/{propertyId}")
    public ResponseEntity<String> removeFromFavorites(@PathVariable Long propertyId) {
        favoriteService.removeFromFavorites(propertyId);
        return ResponseEntity.ok("Property removed from favorites");
    }

    @Operation(summary = "Get favorite properties", 
               description = "Get all properties in buyer's favorites list")
    @GetMapping
    public ResponseEntity<List<Property>> getFavoriteProperties() {
        List<Property> properties = favoriteService.getFavoriteProperties();
        return ResponseEntity.ok(properties);
    }

    @Operation(summary = "Check if property is in favorites", 
               description = "Check if a specific property is in buyer's favorites")
    @GetMapping("/check/{propertyId}")
    public ResponseEntity<Boolean> isPropertyInFavorites(@PathVariable Long propertyId) {
        boolean isFavorite = favoriteService.isPropertyInFavorites(propertyId);
        return ResponseEntity.ok(isFavorite);
    }
}