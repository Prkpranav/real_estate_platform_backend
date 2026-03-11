package com.realestate.repository;

import com.realestate.entity.Appointment;
import com.realestate.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    
    List<Appointment> findByBuyer(User buyer);
    
    List<Appointment> findBySeller(User seller);
    
    List<Appointment> findByBuyerOrderByScheduledDateDesc(User buyer);
    
    List<Appointment> findBySellerOrderByScheduledDateDesc(User seller);
    
    @Query("SELECT a FROM Appointment a WHERE a.buyer = :buyer AND a.status = :status")
    List<Appointment> findByBuyerAndStatus(@Param("buyer") User buyer, 
                                          @Param("status") Appointment.AppointmentStatus status);
    
    @Query("SELECT a FROM Appointment a WHERE a.seller = :seller AND a.status = :status")
    List<Appointment> findBySellerAndStatus(@Param("seller") User seller, 
                                           @Param("status") Appointment.AppointmentStatus status);
    
    @Query("SELECT a FROM Appointment a WHERE a.scheduledDate BETWEEN :startDate AND :endDate")
    List<Appointment> findAppointmentsBetweenDates(@Param("startDate") LocalDateTime startDate,
                                                   @Param("endDate") LocalDateTime endDate);
    
    long countBySellerAndStatus(User seller, Appointment.AppointmentStatus status);
}