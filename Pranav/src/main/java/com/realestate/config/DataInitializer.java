package com.realestate.config;

import com.realestate.entity.User;
import com.realestate.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Create admin user if doesn't exist
        if (!userRepository.existsByEmail("admin@realestate.com")) {
            User admin = new User();
            admin.setFullName("System Administrator");
            admin.setEmail("admin@realestate.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setPhoneNumber("+1234567890");
            admin.setRole(User.Role.ADMIN);
            admin.setAccountStatus(User.AccountStatus.ACTIVE);
            userRepository.save(admin);
            
            System.out.println("✅ Admin user created:");
            System.out.println("   Email: admin@realestate.com");
            System.out.println("   Password: admin123");
        }

        // Create sample buyer if doesn't exist
        if (!userRepository.existsByEmail("buyer@example.com")) {
            User buyer = new User();
            buyer.setFullName("John Buyer");
            buyer.setEmail("buyer@example.com");
            buyer.setPassword(passwordEncoder.encode("buyer123"));
            buyer.setPhoneNumber("+1234567891");
            buyer.setRole(User.Role.BUYER);
            buyer.setAccountStatus(User.AccountStatus.ACTIVE);
            userRepository.save(buyer);
            
            System.out.println("✅ Sample buyer created:");
            System.out.println("   Email: buyer@example.com");
            System.out.println("   Password: buyer123");
        }

        // Create sample seller if doesn't exist
        if (!userRepository.existsByEmail("seller@example.com")) {
            User seller = new User();
            seller.setFullName("Jane Seller");
            seller.setEmail("seller@example.com");
            seller.setPassword(passwordEncoder.encode("seller123"));
            seller.setPhoneNumber("+1234567892");
            seller.setRole(User.Role.SELLER);
            seller.setAccountStatus(User.AccountStatus.ACTIVE);
            seller.setPaymentStatus(User.PaymentStatus.PAID);
            userRepository.save(seller);
            
            System.out.println("✅ Sample seller created:");
            System.out.println("   Email: seller@example.com");
            System.out.println("   Password: seller123");
        }

        System.out.println("\n🚀 Real Estate Platform is ready!");
        System.out.println("📚 API Documentation: http://localhost:8080/swagger-ui.html");
        System.out.println("🔍 API Endpoints: http://localhost:8080/api-docs");
    }
}