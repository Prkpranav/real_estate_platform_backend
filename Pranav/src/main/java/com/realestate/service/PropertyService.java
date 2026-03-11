package com.realestate.service;

import com.realestate.dto.PropertyRequest;
import com.realestate.entity.Property;
import com.realestate.entity.User;
import com.realestate.repository.PropertyRepository;
import com.realestate.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PropertyService {

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationService notificationService;

    public Property createProperty(PropertyRequest request) {
        User seller = getCurrentUser();
        
        if (seller.getRole() != User.Role.SELLER) {
            throw new RuntimeException("Only sellers can create properties");
        }
        
        if (seller.getPaymentStatus() != User.PaymentStatus.PAID) {
            throw new RuntimeException("Seller must have paid status to create properties");
        }

        Property property = new Property();
        property.setTitle(request.getTitle());
        property.setDescription(request.getDescription());
        property.setPrice(request.getPrice());
        property.setConfiguration(request.getConfiguration());
        property.setCity(request.getCity());
        property.setLocality(request.getLocality());
        property.setState(request.getState());
        property.setBudgetMin(request.getBudgetMin());
        property.setBudgetMax(request.getBudgetMax());
        property.setPossessionDate(request.getPossessionDate());
        property.setAmenities(request.getAmenities());
        property.setFlatVideoUrl(request.getFlatVideoUrl());
        property.setBuildingVideoUrl(request.getBuildingVideoUrl());
        property.setIsPremium(request.getIsPremium());
        property.setSeller(seller);
        property.setStatus(Property.PropertyStatus.PENDING);

        return propertyRepository.save(property);
    }

    public Property updateProperty(Long propertyId, PropertyRequest request) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));

        User currentUser = getCurrentUser();
        if (!property.getSeller().getId().equals(currentUser.getId()) && 
            currentUser.getRole() != User.Role.ADMIN) {
            throw new RuntimeException("You can only update your own properties");
        }

        property.setTitle(request.getTitle());
        property.setDescription(request.getDescription());
        property.setPrice(request.getPrice());
        property.setConfiguration(request.getConfiguration());
        property.setCity(request.getCity());
        property.setLocality(request.getLocality());
        property.setState(request.getState());
        property.setBudgetMin(request.getBudgetMin());
        property.setBudgetMax(request.getBudgetMax());
        property.setPossessionDate(request.getPossessionDate());
        property.setAmenities(request.getAmenities());
        property.setFlatVideoUrl(request.getFlatVideoUrl());
        property.setBuildingVideoUrl(request.getBuildingVideoUrl());
        property.setIsPremium(request.getIsPremium());

        return propertyRepository.save(property);
    }

    public Page<Property> getApprovedProperties(Pageable pageable) {
        return propertyRepository.findApprovedPropertiesOrderByPremium(pageable);
    }

    public Page<Property> searchProperties(String city, String configuration, 
                                         BigDecimal minBudget, BigDecimal maxBudget,
                                         LocalDateTime possessionFrom, LocalDateTime possessionTo,
                                         Pageable pageable) {
        return propertyRepository.searchProperties(city, configuration, minBudget, 
                maxBudget, possessionFrom, possessionTo, pageable);
    }

    public Property getPropertyById(Long id) {
        return propertyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Property not found"));
    }

    public List<Property> getSellerProperties() {
        User seller = getCurrentUser();
        return propertyRepository.findBySeller(seller);
    }

    public void deleteProperty(Long propertyId) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));

        User currentUser = getCurrentUser();
        if (!property.getSeller().getId().equals(currentUser.getId()) && 
            currentUser.getRole() != User.Role.ADMIN) {
            throw new RuntimeException("You can only delete your own properties");
        }

        propertyRepository.delete(property);
    }

    public Property approveProperty(Long propertyId) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));

        property.setStatus(Property.PropertyStatus.APPROVED);
        Property savedProperty = propertyRepository.save(property);

        // Send notification to seller
        notificationService.sendNotification(
                property.getSeller(),
                "Property Approved",
                "Your property '" + property.getTitle() + "' has been approved and is now live!",
                com.realestate.entity.Notification.NotificationType.PROPERTY_APPROVED
        );

        return savedProperty;
    }

    public Property rejectProperty(Long propertyId) {
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));

        property.setStatus(Property.PropertyStatus.REJECTED);
        Property savedProperty = propertyRepository.save(property);

        // Send notification to seller
        notificationService.sendNotification(
                property.getSeller(),
                "Property Rejected",
                "Your property '" + property.getTitle() + "' has been rejected. Please review and update.",
                com.realestate.entity.Notification.NotificationType.PROPERTY_REJECTED
        );

        return savedProperty;
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}