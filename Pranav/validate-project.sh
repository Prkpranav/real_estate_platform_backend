#!/bin/bash

echo "🔍 Real Estate Platform - Project Validation"
echo "=============================================="

# Check if Java 17 is available
echo "☕ Java Version:"
java -version

echo ""
echo "📁 Project Structure Validation:"

# Check main application file
if [ -f "src/main/java/com/realestate/RealEstatePlatformApplication.java" ]; then
    echo "✅ Main Application class exists"
else
    echo "❌ Main Application class missing"
fi

# Check key configuration files
if [ -f "pom.xml" ]; then
    echo "✅ Maven POM file exists"
else
    echo "❌ Maven POM file missing"
fi

if [ -f "src/main/resources/application.yml" ]; then
    echo "✅ Application configuration exists"
else
    echo "❌ Application configuration missing"
fi

# Check entities
echo ""
echo "🏗️  Entity Classes:"
entities=("User" "Property" "Favorite" "Appointment" "Notification")
for entity in "${entities[@]}"; do
    if [ -f "src/main/java/com/realestate/entity/${entity}.java" ]; then
        echo "✅ ${entity} entity exists"
    else
        echo "❌ ${entity} entity missing"
    fi
done

# Check repositories
echo ""
echo "🗄️  Repository Classes:"
repos=("UserRepository" "PropertyRepository" "FavoriteRepository" "AppointmentRepository" "NotificationRepository")
for repo in "${repos[@]}"; do
    if [ -f "src/main/java/com/realestate/repository/${repo}.java" ]; then
        echo "✅ ${repo} exists"
    else
        echo "❌ ${repo} missing"
    fi
done

# Check services
echo ""
echo "⚙️  Service Classes:"
services=("AuthService" "PropertyService" "FavoriteService" "AppointmentService" "NotificationService" "AdminService")
for service in "${services[@]}"; do
    if [ -f "src/main/java/com/realestate/service/${service}.java" ]; then
        echo "✅ ${service} exists"
    else
        echo "❌ ${service} missing"
    fi
done

# Check controllers
echo ""
echo "🎮 Controller Classes:"
controllers=("AuthController" "PropertyController" "FavoriteController" "AppointmentController" "AdminController" "NotificationController")
for controller in "${controllers[@]}"; do
    if [ -f "src/main/java/com/realestate/controller/${controller}.java" ]; then
        echo "✅ ${controller} exists"
    else
        echo "❌ ${controller} missing"
    fi
done

# Check configuration
echo ""
echo "🔧 Configuration Classes:"
configs=("SecurityConfig" "SwaggerConfig" "JwtUtil" "DataInitializer")
for config in "${configs[@]}"; do
    if [ -f "src/main/java/com/realestate/config/${config}.java" ]; then
        echo "✅ ${config} exists"
    else
        echo "❌ ${config} missing"
    fi
done

echo ""
echo "📖 Documentation:"
if [ -f "README.md" ]; then
    echo "✅ README.md exists"
else
    echo "❌ README.md missing"
fi

echo ""
echo "🏆 Project Validation Complete!"
echo ""
echo "🚀 To run the application:"
echo "1. Install Maven (if not already installed)"
echo "2. Set up MySQL database"
echo "3. Run: mvn spring-boot:run"
echo "4. Access Swagger UI at: http://localhost:8080/swagger-ui.html"
echo ""
echo "🔑 Default Login Credentials:"
echo "Admin: admin@realestate.com / admin123"
echo "Buyer: buyer@example.com / buyer123" 
echo "Seller: seller@example.com / seller123"