# Real Estate Platform - Testing Guide

## Quick Start Testing

### 1. Setup & Run Application

```bash
# Install Maven (if needed)
brew install maven  # On macOS
# or use apt/yum on Linux

# Start MySQL Database
# Make sure MySQL is running on localhost:3306
# Database will be created automatically

# Run Application
mvn spring-boot:run

# Application will start on http://localhost:8080
```

### 2. Access API Documentation

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/api-docs

### 3. Test Authentication Flow

#### Register Users
```bash
# Register a Buyer
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "Test Buyer",
    "email": "testbuyer@example.com", 
    "password": "password123",
    "phoneNumber": "+1234567890",
    "role": "BUYER"
  }'

# Register a Seller
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "Test Seller",
    "email": "testseller@example.com",
    "password": "password123", 
    "phoneNumber": "+1234567891",
    "role": "SELLER"
  }'
```

#### Login Users
```bash
# Login as Admin
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "admin@realestate.com",
    "password": "admin123"
  }'
# Save the JWT token from response

# Login as Buyer
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "buyer@example.com", 
    "password": "buyer123"
  }'

# Login as Seller  
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "seller@example.com",
    "password": "seller123"
  }'
```

### 4. Test Core Functionality

#### Property Management (Seller)
```bash
# Create Property (use seller JWT token)
curl -X POST http://localhost:8080/api/properties \
  -H "Authorization: Bearer YOUR_SELLER_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Beautiful 3BHK Apartment",
    "description": "Spacious apartment with modern amenities",
    "price": 5000000,
    "configuration": "3BHK", 
    "city": "Pune",
    "locality": "Hinjewadi",
    "state": "Maharashtra",
    "amenities": ["Swimming Pool", "Gym", "Parking"],
    "isPremium": true
  }'
```

#### Admin Approval (Admin)
```bash
# Approve Property (use admin JWT token)
curl -X PUT http://localhost:8080/api/admin/properties/1/approve \
  -H "Authorization: Bearer YOUR_ADMIN_JWT_TOKEN"

# Get Dashboard Stats
curl -X GET http://localhost:8080/api/admin/dashboard \
  -H "Authorization: Bearer YOUR_ADMIN_JWT_TOKEN"
```

#### Public Property Search (No Auth Required)
```bash
# Get All Approved Properties
curl -X GET "http://localhost:8080/api/properties/public?page=0&size=10"

# Search Properties with Filters
curl -X GET "http://localhost:8080/api/properties/public/search?city=Pune&configuration=3BHK&minBudget=4000000&maxBudget=6000000"
```

#### Favorites (Buyer)
```bash
# Add to Favorites
curl -X POST http://localhost:8080/api/favorites/1 \
  -H "Authorization: Bearer YOUR_BUYER_JWT_TOKEN"

# Get Favorites
curl -X GET http://localhost:8080/api/favorites \
  -H "Authorization: Bearer YOUR_BUYER_JWT_TOKEN"
```

#### Appointments (Buyer)
```bash
# Schedule Appointment
curl -X POST http://localhost:8080/api/appointments \
  -H "Authorization: Bearer YOUR_BUYER_JWT_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "propertyId": 1,
    "appointmentType": "VIDEO_CALL",
    "scheduledDate": "2025-03-01T10:00:00",
    "buyerNotes": "Looking forward to the virtual tour"
  }'
```

## Manual Testing Checklist

### ✅ Authentication & Authorization
- [ ] User registration (Buyer, Seller, Admin)
- [ ] User login with valid credentials
- [ ] JWT token generation and validation
- [ ] Role-based access control
- [ ] Invalid credential handling

### ✅ Property Management
- [ ] Create property (Seller only)
- [ ] Update property (Owner only)
- [ ] Delete property (Owner only)  
- [ ] Admin property approval workflow
- [ ] Public property listing (no auth)
- [ ] Property search with filters

### ✅ Favorites System
- [ ] Add property to favorites (Buyer only)
- [ ] Remove from favorites
- [ ] View favorite properties
- [ ] Duplicate favorite prevention

### ✅ Appointment System
- [ ] Schedule appointment (Buyer only)
- [ ] View buyer appointments
- [ ] View seller appointments
- [ ] Update appointment status
- [ ] Notification generation

### ✅ Admin Functions
- [ ] User management (view, approve, block)
- [ ] Property approval/rejection
- [ ] Dashboard statistics
- [ ] Seller payment status management

### ✅ Notification System
- [ ] View notifications
- [ ] Mark as read functionality
- [ ] Unread count
- [ ] Automatic notification creation

## Expected Response Formats

### Successful Authentication Response
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "tokenType": "Bearer",
  "userId": 1,
  "email": "user@example.com",
  "fullName": "User Name",
  "role": "BUYER"
}
```

### Property Response
```json
{
  "id": 1,
  "title": "Beautiful 3BHK Apartment",
  "price": 5000000,
  "configuration": "3BHK",
  "city": "Pune",
  "status": "APPROVED",
  "isPremium": true,
  "seller": {
    "id": 2,
    "fullName": "Seller Name"
  }
}
```

### Error Response
```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Email already exists!",
  "timestamp": "2025-02-25T12:00:00"
}
```

## Database Verification

After running tests, verify data in MySQL:

```sql
-- Check users
SELECT * FROM users;

-- Check properties  
SELECT * FROM properties;

-- Check appointments
SELECT * FROM appointments;

-- Check favorites
SELECT * FROM favorites;

-- Check notifications
SELECT * FROM notifications;
```

## Performance Testing

- Test with multiple concurrent users
- Verify search performance with large datasets
- Check database query optimization
- Monitor response times for different endpoints

## Security Testing

- Test unauthorized access attempts
- Verify JWT token expiration
- Test role-based access violations
- Validate input sanitization

This comprehensive testing approach ensures all functionality works as expected and meets the requirements specified in the machine test.