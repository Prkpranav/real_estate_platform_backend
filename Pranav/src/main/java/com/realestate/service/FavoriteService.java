package com.realestate.service;

import com.realestate.entity.Favorite;
import com.realestate.entity.Property;
import com.realestate.entity.User;
import com.realestate.repository.FavoriteRepository;
import com.realestate.repository.PropertyRepository;
import com.realestate.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FavoriteService {

    @Autowired
    private FavoriteRepository favoriteRepository;

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private UserRepository userRepository;

    public Favorite addToFavorites(Long propertyId) {
        User buyer = getCurrentUser();
        
        if (buyer.getRole() != User.Role.BUYER) {
            throw new RuntimeException("Only buyers can add favorites");
        }

        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));

        if (favoriteRepository.existsByBuyerAndProperty(buyer, property)) {
            throw new RuntimeException("Property already in favorites");
        }

        Favorite favorite = new Favorite();
        favorite.setBuyer(buyer);
        favorite.setProperty(property);

        return favoriteRepository.save(favorite);
    }

    @Transactional
    public void removeFromFavorites(Long propertyId) {
        User buyer = getCurrentUser();
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));

        if (!favoriteRepository.existsByBuyerAndProperty(buyer, property)) {
            throw new RuntimeException("Property not in favorites");
        }

        favoriteRepository.deleteByBuyerAndProperty(buyer, property);
    }

    public List<Property> getFavoriteProperties() {
        User buyer = getCurrentUser();
        return favoriteRepository.findFavoritePropertiesByBuyer(buyer);
    }

    public boolean isPropertyInFavorites(Long propertyId) {
        User buyer = getCurrentUser();
        Property property = propertyRepository.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));

        return favoriteRepository.existsByBuyerAndProperty(buyer, property);
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}