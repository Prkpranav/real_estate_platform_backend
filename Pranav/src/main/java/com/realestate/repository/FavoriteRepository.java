package com.realestate.repository;

import com.realestate.entity.Favorite;
import com.realestate.entity.Property;
import com.realestate.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    
    List<Favorite> findByBuyer(User buyer);
    
    Optional<Favorite> findByBuyerAndProperty(User buyer, Property property);
    
    boolean existsByBuyerAndProperty(User buyer, Property property);
    
    void deleteByBuyerAndProperty(User buyer, Property property);
    
    @Query("SELECT f.property FROM Favorite f WHERE f.buyer = :buyer ORDER BY f.createdAt DESC")
    List<Property> findFavoritePropertiesByBuyer(@Param("buyer") User buyer);
    
    long countByProperty(Property property);
}