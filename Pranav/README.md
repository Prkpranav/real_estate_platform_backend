# Real Estate Platform - Backend API

A comprehensive Spring Boot backend application for a real estate platform supporting Buyers, Sellers, and Admins.

## Features

### 🔐 Authentication & Authorization
- JWT-based authentication
- Role-based access control (BUYER, SELLER, ADMIN)
- Spring Security integration
- Secure user registration and login

### 👥 User Management
- **Buyers**: Browse properties, save favorites, schedule appointments
- **Sellers**: Create and manage property listings (requires paid status)
- **Admins**: Manage users, approve properties, oversee platform

### 🏡 Property Management
- Create, update, and delete property listings
- Property approval workflow
- Premium listing support
- Image and video URL storage
- Location-based properties with mock coordinates

### 🔍 Advanced Search & Filtering
- Search by location, configuration, budget range
- Possession date filtering
- Premium listings prioritized
- Efficient database queries

### ❤️ Favorites System
- Buyers can save favorite properties
- User-specific favorites management
- Quick favorite status checking

### 📅 Appointment System
- Schedule video calls or site visits
- Status tracking (scheduled, completed, cancelled)
- Automatic notifications to both parties
- Seller and buyer notes support

### 🔔 Notification System
- Automated notifications for key events
- Multiple delivery channels (email, SMS, WhatsApp) - mocked
- Mark as read functionality
- Notification history

### 👨‍💼 Admin Dashboard
- Comprehensive user management
- Property approval/rejection
- System-wide statistics
- Appointment oversight

## Tech Stack

- **Java 17**
- **Spring Boot 3.1.0**
- **Spring Security** - Authentication & Authorization
- **Spring Data JPA** - Database operations
- **MySQL** - Database
- **JWT** - Token-based authentication
- **Swagger/OpenAPI 3** - API documentation
- **Maven** - Dependency management

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+

### Installation

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd real-estate-platform
   ```

2. **Configure Database**
   ```sql
   CREATE DATABASE realestate_db;
   ```
   
   Update `src/main/resources/application.yml`:
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/realestate_db
       username: your_username
       password: your_password
   ```

3. **Build and Run**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

4. **Access the Application**
   - API Base URL: `http://localhost:8080`
   - Swagger UI: `http://localhost:8080/swagger-ui.html`
   - API Docs: `http://localhost:8080/api-docs`

## API Documentation

### Authentication Endpoints
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - User login

### Public Property Endpoints (No authentication required)
- `GET /api/properties/public` - Get approved properties
- `GET /api/properties/public/search` - Search properties with filters
- `GET /api/properties/public/{id}` - Get property details

### Authenticated Endpoints

#### Property Management (Sellers)
- `POST /api/properties` - Create property
- `PUT /api/properties/{id}` - Update property
- `GET /api/properties/my-properties` - Get seller's properties
- `DELETE /api/properties/{id}` - Delete property

#### Favorites (Buyers)
- `POST /api/favorites/{propertyId}` - Add to favorites
- `DELETE /api/favorites/{propertyId}` - Remove from favorites
- `GET /api/favorites` - Get favorite properties

#### Appointments
- `POST /api/appointments` - Schedule appointment (Buyers)
- `GET /api/appointments/buyer` - Get buyer appointments
- `GET /api/appointments/seller` - Get seller appointments
- `PUT /api/appointments/{id}/status` - Update appointment status

#### Admin Endpoints
- `GET /api/admin/dashboard` - Get dashboard statistics
- `GET /api/admin/users` - Get all users
- `PUT /api/admin/users/{id}/approve` - Approve user
- `PUT /api/admin/properties/{id}/approve` - Approve property

## Database Schema

### Users Table
- User authentication and profile information
- Role-based access (BUYER, SELLER, ADMIN)
- Payment status for sellers
- Account status management

### Properties Table
- Property details and metadata
- Status workflow (PENDING → APPROVED/REJECTED)
- Premium listing support
- Location and pricing information

### Appointments Table
- Buyer-seller appointment scheduling
- Type (VIDEO_CALL, SITE_VISIT)
- Status tracking and notes

### Favorites Table
- User-property relationship
- Unique constraints for data integrity

### Notifications Table
- System notifications with delivery tracking
- Audit trail for user communications

## Security Features

- JWT token-based authentication
- Role-based authorization using Spring Security
- Password encryption using BCrypt
- Secure API endpoints with proper access controls
- Input validation and sanitization

## Business Logic

### Seller Registration Flow
1. Seller registers with PENDING_APPROVAL status
2. Admin approves seller account
3. Seller must have PAID payment status to create properties
4. All properties require admin approval before going live

### Property Lifecycle
1. Seller creates property (PENDING status)
2. Admin reviews and approves/rejects
3. Approved properties appear in public listings
4. Premium properties get higher visibility

### Appointment System
1. Buyers schedule appointments for approved properties
2. Both parties receive notifications
3. Status can be updated by either party
4. Seller can add notes for follow-up

## Testing

The application includes comprehensive error handling and validation:

- Input validation using Bean Validation
- Global exception handling
- Proper HTTP status codes
- Detailed error messages

## Deployment Notes

- Configure environment-specific properties
- Set up proper MySQL database with indexes
- Configure JWT secret key for production
- Set up proper logging levels
- Consider using connection pooling for database

## API Usage Examples

### Register as Seller
```json
POST /api/auth/register
{
    "fullName": "John Builder",
    "email": "john@example.com",
    "password": "password123",
    "phoneNumber": "+1234567890",
    "role": "SELLER"
}
```

### Create Property (Seller)
```json
POST /api/properties
Authorization: Bearer <jwt-token>
{
    "title": "Beautiful 3BHK Apartment",
    "description": "Spacious apartment with modern amenities",
    "price": 5000000,
    "configuration": "3BHK",
    "city": "Pune",
    "locality": "Hinjewadi",
    "state": "Maharashtra",
    "amenities": ["Swimming Pool", "Gym", "Parking"],
    "isPremium": true
}
```

### Search Properties (Public)
```
GET /api/properties/public/search?city=Pune&configuration=3BHK&minBudget=4000000&maxBudget=6000000
```

## License

This project is developed as part of a technical assessment for demonstrating backend development skills using Spring Boot and related technologies.

---

**Developer**: Pranav Kanekar  
**Email**: prkpranav107@gmail.com  
**LinkedIn**: [pranav-kanekar](https://linkedin.com/in/pranav-kanekar)