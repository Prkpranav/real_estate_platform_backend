package com.realestate.service;

import com.realestate.dto.AppointmentRequest;
import com.realestate.entity.Appointment;
import com.realestate.entity.Property;
import com.realestate.entity.User;
import com.realestate.repository.AppointmentRepository;
import com.realestate.repository.PropertyRepository;
import com.realestate.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationService notificationService;

    public Appointment scheduleAppointment(AppointmentRequest request) {
        User buyer = getCurrentUser();
        
        if (buyer.getRole() != User.Role.BUYER) {
            throw new RuntimeException("Only buyers can schedule appointments");
        }

        Property property = propertyRepository.findById(request.getPropertyId())
                .orElseThrow(() -> new RuntimeException("Property not found"));

        if (property.getStatus() != Property.PropertyStatus.APPROVED) {
            throw new RuntimeException("Can only schedule appointments for approved properties");
        }

        Appointment appointment = new Appointment();
        appointment.setBuyer(buyer);
        appointment.setSeller(property.getSeller());
        appointment.setProperty(property);
        appointment.setAppointmentType(request.getAppointmentType());
        appointment.setScheduledDate(request.getScheduledDate());
        appointment.setBuyerNotes(request.getBuyerNotes());
        appointment.setStatus(Appointment.AppointmentStatus.SCHEDULED);

        Appointment savedAppointment = appointmentRepository.save(appointment);

        // Send notifications
        notificationService.sendNotification(
                property.getSeller(),
                "New Appointment Scheduled",
                "You have a new " + request.getAppointmentType().toString().toLowerCase().replace("_", " ") + 
                " appointment for property: " + property.getTitle(),
                com.realestate.entity.Notification.NotificationType.APPOINTMENT_SCHEDULED
        );

        notificationService.sendNotification(
                buyer,
                "Appointment Confirmed",
                "Your appointment for " + property.getTitle() + " has been scheduled",
                com.realestate.entity.Notification.NotificationType.APPOINTMENT_SCHEDULED
        );

        return savedAppointment;
    }

    public List<Appointment> getBuyerAppointments() {
        User buyer = getCurrentUser();
        return appointmentRepository.findByBuyerOrderByScheduledDateDesc(buyer);
    }

    public List<Appointment> getSellerAppointments() {
        User seller = getCurrentUser();
        return appointmentRepository.findBySellerOrderByScheduledDateDesc(seller);
    }

    public Appointment updateAppointmentStatus(Long appointmentId, Appointment.AppointmentStatus status) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        User currentUser = getCurrentUser();
        if (!appointment.getSeller().getId().equals(currentUser.getId()) && 
            !appointment.getBuyer().getId().equals(currentUser.getId()) &&
            currentUser.getRole() != User.Role.ADMIN) {
            throw new RuntimeException("You can only update your own appointments");
        }

        appointment.setStatus(status);
        Appointment savedAppointment = appointmentRepository.save(appointment);

        // Send notification about status update
        User notificationRecipient = currentUser.getId().equals(appointment.getBuyer().getId()) ? 
                appointment.getSeller() : appointment.getBuyer();

        notificationService.sendNotification(
                notificationRecipient,
                "Appointment Updated",
                "Your appointment for " + appointment.getProperty().getTitle() + 
                " has been " + status.toString().toLowerCase(),
                com.realestate.entity.Notification.NotificationType.APPOINTMENT_UPDATED
        );

        return savedAppointment;
    }

    public Appointment updateSellerNotes(Long appointmentId, String sellerNotes) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new RuntimeException("Appointment not found"));

        User currentUser = getCurrentUser();
        if (!appointment.getSeller().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Only the seller can update seller notes");
        }

        appointment.setSellerNotes(sellerNotes);
        return appointmentRepository.save(appointment);
    }

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}