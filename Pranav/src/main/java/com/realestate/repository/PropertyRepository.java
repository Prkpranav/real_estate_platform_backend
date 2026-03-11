package com.realestate.repository;

import com.realestate.entity.Property;
import com.realestate.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {
    
    Page<Property> findByStatus(Property.PropertyStatus status, Pageable pageable);
    
    List<Property> findBySeller(User seller);
    
    @Query("SELECT p FROM Property p WHERE p.status = 'APPROVED' " +
           "ORDER BY p.isPremium DESC, p.createdAt DESC")
    Page<Property> findApprovedPropertiesOrderByPremium(Pageable pageable);
    
    @Query("SELECT p FROM Property p WHERE p.status = 'APPROVED' " +
           "AND (:city IS NULL OR LOWER(p.city) LIKE LOWER(CONCAT('%', :city, '%'))) " +
           "AND (:configuration IS NULL OR LOWER(p.configuration) = LOWER(:configuration)) " +
           "AND (:minBudget IS NULL OR p.price >= :minBudget) " +
           "AND (:maxBudget IS NULL OR p.price <= :maxBudget) " +
           "AND (:possessionFrom IS NULL OR p.possessionDate >= :possessionFrom) " +
           "AND (:possessionTo IS NULL OR p.possessionDate <= :possessionTo) " +
           "ORDER BY p.isPremium DESC, p.createdAt DESC")
    Page<Property> searchProperties(
            @Param("city") String city,
            @Param("configuration") String configuration, 
            @Param("minBudget") BigDecimal minBudget,
            @Param("maxBudget") BigDecimal maxBudget,
            @Param("possessionFrom") LocalDateTime possessionFrom,
            @Param("possessionTo") LocalDateTime possessionTo,
            Pageable pageable);
    
    List<Property> findBySellerAndStatus(User seller, Property.PropertyStatus status);
    
    @Query("SELECT COUNT(p) FROM Property p WHERE p.seller = :seller AND p.status = 'APPROVED'")
    long countApprovedPropertiesBySeller(@Param("seller") User seller);
}