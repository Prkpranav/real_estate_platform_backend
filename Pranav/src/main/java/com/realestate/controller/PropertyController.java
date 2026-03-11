package com.realestate.controller;

import com.realestate.dto.PropertyRequest;
import com.realestate.entity.Property;
import com.realestate.service.PropertyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/properties")
@Tag(name = "Property Management", description = "Property management APIs")
public class PropertyController {

    @Autowired
    private PropertyService propertyService;

    @Operation(summary = "Get all approved properties (Public)", 
               description = "Get paginated list of approved properties, premium listings shown first")
    @GetMapping("/public")
    public ResponseEntity<Page<Property>> getApprovedProperties(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Property> properties = propertyService.getApprovedProperties(pageable);
        return ResponseEntity.ok(properties);
    }

    @Operation(summary = "Search properties (Public)", 
               description = "Search approved properties with filters")
    @GetMapping("/public/search")
    public ResponseEntity<Page<Property>> searchProperties(
            @Parameter(description = "City name") @RequestParam(required = false) String city,
            @Parameter(description = "Configuration (1BHK, 2BHK, etc.)") @RequestParam(required = false) String configuration,
            @Parameter(description = "Minimum budget") @RequestParam(required = false) BigDecimal minBudget,
            @Parameter(description = "Maximum budget") @RequestParam(required = false) BigDecimal maxBudget,
            @Parameter(description = "Possession from date") @RequestParam(required = false) 
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime possessionFrom,
            @Parameter(description = "Possession to date") @RequestParam(required = false) 
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime possessionTo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Property> properties = propertyService.searchProperties(city, configuration, 
                minBudget, maxBudget, possessionFrom, possessionTo, pageable);
        return ResponseEntity.ok(properties);
    }

    @Operation(summary = "Get property by ID (Public)", 
               description = "Get detailed information about a specific property")
    @GetMapping("/public/{id}")
    public ResponseEntity<Property> getProperty(@PathVariable Long id) {
        Property property = propertyService.getPropertyById(id);
        return ResponseEntity.ok(property);
    }

    @Operation(summary = "Create new property", 
               description = "Sellers can create new property listings")
    @SecurityRequirement(name = "bearer-key")
    @PreAuthorize("hasRole('SELLER')")
    @PostMapping
    public ResponseEntity<Property> createProperty(@Valid @RequestBody PropertyRequest request) {
        Property property = propertyService.createProperty(request);
        return ResponseEntity.ok(property);
    }

    @Operation(summary = "Update property", 
               description = "Sellers can update their own properties")
    @SecurityRequirement(name = "bearer-key")
    @PreAuthorize("hasRole('SELLER')")
    @PutMapping("/{id}")
    public ResponseEntity<Property> updateProperty(@PathVariable Long id, 
                                                 @Valid @RequestBody PropertyRequest request) {
        Property property = propertyService.updateProperty(id, request);
        return ResponseEntity.ok(property);
    }

    @Operation(summary = "Get seller's properties", 
               description = "Get all properties belonging to the authenticated seller")
    @SecurityRequirement(name = "bearer-key")
    @PreAuthorize("hasRole('SELLER')")
    @GetMapping("/my-properties")
    public ResponseEntity<List<Property>> getSellerProperties() {
        List<Property> properties = propertyService.getSellerProperties();
        return ResponseEntity.ok(properties);
    }

    @Operation(summary = "Delete property", 
               description = "Sellers can delete their own properties")
    @SecurityRequirement(name = "bearer-key")
    @PreAuthorize("hasRole('SELLER')")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProperty(@PathVariable Long id) {
        propertyService.deleteProperty(id);
        return ResponseEntity.ok("Property deleted successfully");
    }
}