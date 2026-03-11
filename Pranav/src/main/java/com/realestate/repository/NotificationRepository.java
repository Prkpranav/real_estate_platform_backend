package com.realestate.repository;

import com.realestate.entity.Notification;
import com.realestate.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    List<Notification> findByUser(User user);
    
    List<Notification> findByUserOrderByCreatedAtDesc(User user);
    
    @Query("SELECT n FROM Notification n WHERE n.user = :user AND n.isRead = :isRead ORDER BY n.createdAt DESC")
    List<Notification> findByUserAndIsRead(@Param("user") User user, @Param("isRead") Boolean isRead);
    
    long countByUserAndIsRead(User user, Boolean isRead);
    
    List<Notification> findByNotificationType(Notification.NotificationType notificationType);
}