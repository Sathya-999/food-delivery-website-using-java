# 🍛 FoodLoop - Andhra Food Delivery Application

A modern food delivery web application built with Java Servlets, JSP, and MySQL featuring authentic Andhra Pradesh cuisine.

## 🚀 Features

- **User Authentication** - Secure login/signup system
- **Restaurant Browsing** - Browse 10+ authentic Andhra restaurants
- **Menu Ordering** - View menus, add items to cart
- **Quick Buy** - Instant purchase with one-click ordering
- **UPI Payment** - Scan & Pay with PhonePe/GPay/Paytm
- **Order History** - Track all your orders
- **Search** - Find restaurants and dishes easily

## 🛠️ Tech Stack

| Layer | Technology |
|-------|------------|
| Frontend | JSP, HTML5, CSS3, JavaScript |
| Backend | Java Servlets (Jakarta EE) |
| Database | MySQL 8.0 |
| Server | Apache Tomcat 9.0 |
| Payment | Razorpay + UPI QR |

## 📁 Project Structure

```
fooddelivery_modern/
├── src/main/java/com/tap/fooddelivery/
│   ├── controller/     # Servlets (HomeServlet, PaymentPageServlet, etc.)
│   ├── dao/            # Data Access Objects
│   ├── model/          # Entity classes (User, Order, Menu, etc.)
│   └── util/           # Utility classes
├── src/main/webapp/
│   ├── WEB-INF/views/  # JSP pages
│   ├── assets/         # Images, CSS, JS
│   └── web.xml         # Deployment descriptor
├── apache-tomcat-9.0.70/  # Embedded Tomcat server
└── pom.xml             # Maven dependencies
```

## 🏃 How to Run

### Prerequisites
- Java JDK 17+
- MySQL 8.0
- Maven (optional)

### Quick Start

1. **Clone the repository**
   ```bash
   git clone https://github.com/yourusername/FoodDelivery_Project.git
   cd FoodDelivery_Project/fooddelivery_modern
   ```

2. **Setup Database**
   ```sql
   CREATE DATABASE foodloop;
   -- Import the SQL schema from /database/schema.sql
   ```

3. **Configure Database Connection**
   - Edit `src/main/java/com/tap/fooddelivery/util/DBUtil.java`
   - Update MySQL username and password

4. **Run the Application**
   ```bash
   .\run.bat
   ```

5. **Open Browser**
   ```
   http://localhost:8080/fooddelivery_modern/home
   ```

## 📱 Payment Flow

1. User selects food item → Clicks **BUY**
2. Order created with "Pending Payment" status
3. Payment page shows **Merchant QR Code**
4. User scans with PhonePe/GPay/Paytm
5. User confirms payment → Order status updated to "Confirmed"

## 🔐 Security Features

- Session-based authentication
- Password hashing
- POST method for sensitive data (no URL parameters)
- SQL injection prevention with PreparedStatements

## 📸 Screenshots

| Home Page | Payment Page |
|-----------|--------------|
| Browse restaurants & dishes | Scan QR to pay |

## 👨‍💻 Author

**K Sathish Reddy**  
FoodLoop - Delivering authentic Andhra cuisine

## 📄 License

This project is for educational purposes.

---

⭐ Star this repo if you find it helpful!
