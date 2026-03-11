package com.realestate.controller;

import com.realestate.entity.Appointment;
import com.realestate.entity.Property;
import com.realestate.entity.User;
import com.realestate.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@SecurityRequirement(name = "bearer-key")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin", description = "Admin management APIs")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Operation(summary = "Get dashboard statistics", 
               description = "Get comprehensive dashboard statistics for admin")
    @GetMapping("/dashboard")
    public ResponseEntity<AdminService.AdminDashboardStats> getDashboardStats() {
        AdminService.AdminDashboardStats stats = adminService.getDashboardStats();
        return ResponseEntity.ok(stats);
    }

    // User Management
    @Operation(summary = "Get all users", 
               description = "Get list of all users in the system")
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = adminService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @Operation(summary = "Get users by role", 
               description = "Get users filtered by role (BUYER, SELLER, ADMIN)")
    @GetMapping("/users/role/{role}")
    public ResponseEntity<List<User>> getUsersByRole(@PathVariable User.Role role) {
        List<User> users = adminService.getUsersByRole(role);
        return ResponseEntity.ok(users);
    }

    @Operation(summary = "Approve user account", 
               description = "Approve pending user accounts, especially sellers")
    @PutMapping("/users/{userId}/approve")
    public ResponseEntity<User> approveUser(@PathVariable Long userId) {
        User user = adminService.approveUser(userId);
        return ResponseEntity.ok(user);
    }

    @Operation(summary = "Block user account", 
               description = "Block user account to prevent access")
    @PutMapping("/users/{userId}/block")
    public ResponseEntity<User> blockUser(@PathVariable Long userId) {
        User user = adminService.blockUser(userId);
        return ResponseEntity.ok(user);
    }

    @Operation(summary = "Update seller payment status", 
               description = "Update payment status for sellers (PAID/UNPAID)")
    @PutMapping("/sellers/{sellerId}/payment-status")
    public ResponseEntity<User> updateSellerPaymentStatus(@PathVariable Long sellerId, 
                                                         @RequestParam User.PaymentStatus paymentStatus) {
        User seller = adminService.updateSellerPaymentStatus(sellerId, paymentStatus);
        return ResponseEntity.ok(seller);
    }

    // Property Management
    @Operation(summary = "Get all properties", 
               description = "Get paginated list of all properties")
    @GetMapping("/properties")
    public ResponseEntity<Page<Property>> getAllProperties(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Property> properties = adminService.getAllProperties(pageable);
        return ResponseEntity.ok(properties);
    }

    @Operation(summary = "Get properties by status", 
               description = "Get properties filtered by status (PENDING, APPROVED, REJECTED)")
    @GetMapping("/properties/status/{status}")
    public ResponseEntity<Page<Property>> getPropertiesByStatus(@PathVariable Property.PropertyStatus status,
                                                               @RequestParam(defaultValue = "0") int page,
                                                               @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Property> properties = adminService.getPropertiesByStatus(status, pageable);
        return ResponseEntity.ok(properties);
    }

    @Operation(summary = "Approve property", 
               description = "Approve pending property listings")
    @PutMapping("/properties/{propertyId}/approve")
    public ResponseEntity<Property> approveProperty(@PathVariable Long propertyId) {
        Property property = adminService.approveProperty(propertyId);
        return ResponseEntity.ok(property);
    }

    @Operation(summary = "Reject property", 
               description = "Reject property listings")
    @PutMapping("/properties/{propertyId}/reject")
    public ResponseEntity<Property> rejectProperty(@PathVariable Long propertyId) {
        Property property = adminService.rejectProperty(propertyId);
        return ResponseEntity.ok(property);
    }

    // Appointment Management
    @Operation(summary = "Get all appointments", 
               description = "Get list of all appointments in the system")
    @GetMapping("/appointments")
    public ResponseEntity<List<Appointment>> getAllAppointments() {
        List<Appointment> appointments = adminService.getAllAppointments();
        return ResponseEntity.ok(appointments);
    }

    @Operation(summary = "Get appointments by status", 
               description = "Get appointments filtered by status")
    @GetMapping("/appointments/status/{status}")
    public ResponseEntity<List<Appointment>> getAppointmentsByStatus(@PathVariable Appointment.AppointmentStatus status) {
        List<Appointment> appointments = adminService.getAppointmentsByStatus(status);
        return ResponseEntity.ok(appointments);
    }
}