package com.realestate.controller;

import com.realestate.dto.AppointmentRequest;
import com.realestate.entity.Appointment;
import com.realestate.service.AppointmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@SecurityRequirement(name = "bearer-key")
@Tag(name = "Appointments", description = "Appointment management APIs")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    @Operation(summary = "Schedule appointment", 
               description = "Buyers can schedule appointments for properties")
    @PreAuthorize("hasRole('BUYER')")
    @PostMapping
    public ResponseEntity<Appointment> scheduleAppointment(@Valid @RequestBody AppointmentRequest request) {
        Appointment appointment = appointmentService.scheduleAppointment(request);
        return ResponseEntity.ok(appointment);
    }

    @Operation(summary = "Get buyer appointments", 
               description = "Get all appointments for the authenticated buyer")
    @PreAuthorize("hasRole('BUYER')")
    @GetMapping("/buyer")
    public ResponseEntity<List<Appointment>> getBuyerAppointments() {
        List<Appointment> appointments = appointmentService.getBuyerAppointments();
        return ResponseEntity.ok(appointments);
    }

    @Operation(summary = "Get seller appointments", 
               description = "Get all appointments for the authenticated seller")
    @PreAuthorize("hasRole('SELLER')")
    @GetMapping("/seller")
    public ResponseEntity<List<Appointment>> getSellerAppointments() {
        List<Appointment> appointments = appointmentService.getSellerAppointments();
        return ResponseEntity.ok(appointments);
    }

    @Operation(summary = "Update appointment status", 
               description = "Update appointment status (completed, cancelled)")
    @PreAuthorize("hasRole('BUYER') or hasRole('SELLER')")
    @PutMapping("/{id}/status")
    public ResponseEntity<Appointment> updateAppointmentStatus(@PathVariable Long id, 
                                                             @RequestParam Appointment.AppointmentStatus status) {
        Appointment appointment = appointmentService.updateAppointmentStatus(id, status);
        return ResponseEntity.ok(appointment);
    }

    @Operation(summary = "Update seller notes", 
               description = "Sellers can add notes to appointments")
    @PreAuthorize("hasRole('SELLER')")
    @PutMapping("/{id}/seller-notes")
    public ResponseEntity<Appointment> updateSellerNotes(@PathVariable Long id, 
                                                       @RequestBody String sellerNotes) {
        Appointment appointment = appointmentService.updateSellerNotes(id, sellerNotes);
        return ResponseEntity.ok(appointment);
    }
}