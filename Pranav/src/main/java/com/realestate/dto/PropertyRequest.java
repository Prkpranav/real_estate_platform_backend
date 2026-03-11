package com.realestate.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class PropertyRequest {
    
    @NotBlank(message = "Title is required")
    private String title;
    
    private String description;
    
    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    private BigDecimal price;
    
    @NotBlank(message = "Configuration is required")
    private String configuration;
    
    @NotBlank(message = "City is required")
    private String city;
    
    @NotBlank(message = "Locality is required")
    private String locality;
    
    @NotBlank(message = "State is required")
    private String state;
    
    private BigDecimal budgetMin;
    private BigDecimal budgetMax;
    private LocalDateTime possessionDate;
    private List<String> amenities;
    private String flatVideoUrl;
    private String buildingVideoUrl;
    private Boolean isPremium = false;

    // Getters and Setters
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getConfiguration() {
        return configuration;
    }

    public void setConfiguration(String configuration) {
        this.configuration = configuration;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getLocality() {
        return locality;
    }

    public void setLocality(String locality) {
        this.locality = locality;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public BigDecimal getBudgetMin() {
        return budgetMin;
    }

    public void setBudgetMin(BigDecimal budgetMin) {
        this.budgetMin = budgetMin;
    }

    public BigDecimal getBudgetMax() {
        return budgetMax;
    }

    public void setBudgetMax(BigDecimal budgetMax) {
        this.budgetMax = budgetMax;
    }

    public LocalDateTime getPossessionDate() {
        return possessionDate;
    }

    public void setPossessionDate(LocalDateTime possessionDate) {
        this.possessionDate = possessionDate;
    }

    public List<String> getAmenities() {
        return amenities;
    }

    public void setAmenities(List<String> amenities) {
        this.amenities = amenities;
    }

    public String getFlatVideoUrl() {
        return flatVideoUrl;
    }

    public void setFlatVideoUrl(String flatVideoUrl) {
        this.flatVideoUrl = flatVideoUrl;
    }

    public String getBuildingVideoUrl() {
        return buildingVideoUrl;
    }

    public void setBuildingVideoUrl(String buildingVideoUrl) {
        this.buildingVideoUrl = buildingVideoUrl;
    }

    public Boolean getIsPremium() {
        return isPremium;
    }

    public void setIsPremium(Boolean isPremium) {
        this.isPremium = isPremium;
    }
}