package com.realestate.service;

import com.realestate.entity.Appointment;
import com.realestate.entity.Property;
import com.realestate.entity.User;
import com.realestate.repository.AppointmentRepository;
import com.realestate.repository.PropertyRepository;
import com.realestate.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdminService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private NotificationService notificationService;

    // User Management
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<User> getUsersByRole(User.Role role) {
        return userRepository.findByRole(role);
    }

    public User approveUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setAccountStatus(User.AccountStatus.ACTIVE);
        User savedUser = userRepository.save(user);

        // Send notification
        notificationService.sendNotification(
                user,
                "Account Approved",
                "Your account has been approved and is now active!",
                com.realestate.entity.Notification.NotificationType.ACCOUNT_APPROVED
        );

        return savedUser;
    }

    public User blockUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setAccountStatus(User.AccountStatus.BLOCKED);
        return userRepository.save(user);
    }

    public User updateSellerPaymentStatus(Long sellerId, User.PaymentStatus paymentStatus) {
        User seller = userRepository.findById(sellerId)
                .orElseThrow(() -> new RuntimeException("Seller not found"));

        if (seller.getRole() != User.Role.SELLER) {
            throw new RuntimeException("User is not a seller");
        }

        seller.setPaymentStatus(paymentStatus);

        if (paymentStatus == User.PaymentStatus.PAID && 
            seller.getAccountStatus() == User.AccountStatus.PENDING_APPROVAL) {
            seller.setAccountStatus(User.AccountStatus.ACTIVE);
        }

        return userRepository.save(seller);
    }

    // Property Management
    public Page<Property> getAllProperties(Pageable pageable) {
        return propertyRepository.findAll(pageable);
    }

    public Page<Property> getPropertiesByStatus(Property.PropertyStatus status, Pageable pageable) {
        return propertyRepository.findByStatus(status, pageable);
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

    // Appointment Management
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    public List<Appointment> getAppointmentsByStatus(Appointment.AppointmentStatus status) {
        return appointmentRepository.findAll().stream()
                .filter(appointment -> appointment.getStatus() == status)
                .toList();
    }

    // Dashboard Analytics
    public AdminDashboardStats getDashboardStats() {
        AdminDashboardStats stats = new AdminDashboardStats();
        
        // User stats
        stats.totalUsers = userRepository.count();
        stats.totalBuyers = userRepository.findByRole(User.Role.BUYER).size();
        stats.totalSellers = userRepository.findByRole(User.Role.SELLER).size();
        stats.pendingSellerApprovals = userRepository.findByRoleAndAccountStatus(
                User.Role.SELLER, User.AccountStatus.PENDING_APPROVAL).size();

        // Property stats
        stats.totalProperties = propertyRepository.count();
        stats.approvedProperties = propertyRepository.findByStatus(
                Property.PropertyStatus.APPROVED, Pageable.unpaged()).getTotalElements();
        stats.pendingProperties = propertyRepository.findByStatus(
                Property.PropertyStatus.PENDING, Pageable.unpaged()).getTotalElements();

        // Appointment stats
        stats.totalAppointments = appointmentRepository.count();
        stats.scheduledAppointments = appointmentRepository.findAll().stream()
                .filter(a -> a.getStatus() == Appointment.AppointmentStatus.SCHEDULED)
                .count();

        return stats;
    }

    public static class AdminDashboardStats {
        public long totalUsers;
        public long totalBuyers;
        public long totalSellers;
        public long pendingSellerApprovals;
        public long totalProperties;
        public long approvedProperties;
        public long pendingProperties;
        public long totalAppointments;
        public long scheduledAppointments;
    }
}