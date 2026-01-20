# E-Commerce Backend API

Complete e-commerce backend system built with Spring Boot, MongoDB, and payment integration (Mock + Razorpay).

## 🎯 Features

- ✅ Product Management (Create, List, Search)
- ✅ Shopping Cart (Add, View, Clear)
- ✅ Order Management (Create from cart, View, Cancel)
- ✅ Payment Processing (Mock Service + Razorpay Integration)
- ✅ Webhook Support for payment callbacks
- ✅ Stock Management
- ✅ Comprehensive error handling

## 📋 Prerequisites

- Java 21
- Maven 3.6+
- MongoDB (local or Atlas)
- Postman (for API testing)

## 🚀 Getting Started

### 1. Clone and Setup

```bash
git clone <repository-url>
cd razorpayproject
```

### 2. Configure MongoDB

Edit `src/main/resources/application.yaml`:

```yaml
spring:
  data:
    mongodb:
      uri: mongodb://localhost:27017/ecommerce
      # For MongoDB Atlas:
      # uri: mongodb+srv://<username>:<password>@cluster.mongodb.net/ecommerce
```

### 3. Build the Project

```bash
./mvnw clean install
```

### 4. Run the Application

```bash
./mvnw spring-boot:run
```

The API will be available at: `http://localhost:8080`

## 💳 Payment Configuration

### Option 1: Mock Payment Service (Default - For Testing)

The mock service is enabled by default. To use it:

1. Run the mock payment service on port 8081
2. Mock service automatically processes payments after 3 seconds
3. Webhook is called automatically

### Option 2: Razorpay Integration (Bonus Points)

To enable Razorpay:

1. Get Razorpay credentials from https://razorpay.com/
2. Update `application.yaml`:

```yaml
payment:
  mock:
    enabled: false
  razorpay:
    enabled: true
    key-id: your_razorpay_key_id
    key-secret: your_razorpay_key_secret
    webhook-secret: your_webhook_secret
```

3. Set environment variables (recommended):

```bash
export RAZORPAY_KEY_ID=your_key_id
export RAZORPAY_KEY_SECRET=your_key_secret
export RAZORPAY_WEBHOOK_SECRET=your_webhook_secret
```

## 📚 API Documentation

### Base URL
```
http://localhost:8080
```

### 1. Product APIs

#### Create Product
```http
POST /api/products
Content-Type: application/json

{
  "name": "Laptop",
  "description": "Gaming Laptop",
  "price": 50000.0,
  "stock": 10
}
```

#### Get All Products
```http
GET /api/products
```

#### Get Product by ID
```http
GET /api/products/{id}
```

#### Search Products
```http
GET /api/products/search?q=laptop
```

### 2. Cart APIs

#### Add to Cart
```http
POST /api/cart/add
Content-Type: application/json

{
  "userId": "user123",
  "productId": "product_id_here",
  "quantity": 2
}
```

#### View Cart
```http
GET /api/cart/{userId}
```

#### Clear Cart
```http
DELETE /api/cart/{userId}/clear
```

#### Remove Cart Item
```http
DELETE /api/cart/item/{cartItemId}
```

### 3. Order APIs

#### Create Order from Cart
```http
POST /api/orders
Content-Type: application/json

{
  "userId": "user123"
}
```

#### Get Order Details
```http
GET /api/orders/{orderId}
```

#### Get User's Orders
```http
GET /api/orders/user/{userId}
```

#### Cancel Order
```http
POST /api/orders/{orderId}/cancel
```

### 4. Payment APIs

#### Create Payment
```http
POST /api/payments/create
Content-Type: application/json

{
  "orderId": "order_id_here",
  "amount": 100000.0
}
```

#### Get Payment by Order ID
```http
GET /api/payments/order/{orderId}
```

### 5. Webhook APIs

#### Payment Webhook (Mock Service)
```http
POST /api/webhooks/payment
Content-Type: application/json

{
  "orderId": "order_id_here",
  "paymentId": "pay_mock_12345",
  "status": "SUCCESS",
  "amount": 100000.0
}
```

#### Razorpay Webhook
```http
POST /api/webhooks/razorpay
Content-Type: application/json

{
  "event": "payment.captured",
  "payload": {
    "payment": {
      "id": "pay_razorpay123",
      "order_id": "order_xyz",
      "status": "captured",
      "amount": 10000000
    }
  }
}
```

## 🧪 Testing the Complete Flow

### Automated Testing Script

Run the test script (requires `jq` for JSON parsing):

```bash
./tmp_rovodev_test_data.sh
```

### Manual Testing Steps

1. **Create Products**
   - Create 2-3 products using POST /api/products

2. **Add to Cart**
   - Add products to cart using POST /api/cart/add
   - View cart using GET /api/cart/{userId}

3. **Create Order**
   - Create order from cart using POST /api/orders
   - Note the order ID and total amount

4. **Process Payment**
   - Create payment using POST /api/payments/create
   - Wait 3 seconds for mock service to process

5. **Verify Order Status**
   - Check order status using GET /api/orders/{orderId}
   - Status should be "PAID"

6. **Check Payment Status**
   - Get payment details using GET /api/payments/order/{orderId}
   - Status should be "SUCCESS"

## 📊 Database Schema

### Collections

- **users** - User information
- **products** - Product catalog
- **cart_items** - Shopping cart items
- **orders** - Order records
- **payments** - Payment transactions

### Order Status Flow

```
CREATED → PAID (on successful payment)
       → FAILED (on failed payment)
       → CANCELLED (on order cancellation)
```

### Payment Status Flow

```
PENDING → SUCCESS (on successful payment)
        → FAILED (on failed payment)
```

## 🐛 Troubleshooting

### MongoDB Connection Issues

1. Ensure MongoDB is running:
```bash
# For local MongoDB
sudo systemctl start mongod

# Check status
sudo systemctl status mongod
```

2. Verify connection string in `application.yaml`

### Mock Payment Service Not Working

1. Ensure mock service is enabled in `application.yaml`
2. Check if port 8081 is available
3. Verify webhook URL in mock service points to `http://localhost:8080`

### Build Errors

1. Clean and rebuild:
```bash
./mvnw clean install -U
```

2. Check Java version:
```bash
java -version  # Should be 21
```

## 📝 Postman Collection

### Import Collection

1. Open Postman
2. Click Import
3. Create new collection: "E-Commerce API"
4. Add the following requests:

### Variables Setup

Set the following collection variables:
- `baseUrl`: `http://localhost:8080`
- `userId`: `user123`
- `productId`: (set after creating product)
- `orderId`: (set after creating order)

### Test Scripts

Add test scripts to automatically capture IDs:

**Create Product - Test Script:**
```javascript
if (pm.response.code === 201) {
    var jsonData = pm.response.json();
    pm.collectionVariables.set("productId", jsonData.id);
}
```

**Create Order - Test Script:**
```javascript
if (pm.response.code === 201) {
    var jsonData = pm.response.json();
    pm.collectionVariables.set("orderId", jsonData.id);
    pm.collectionVariables.set("orderAmount", jsonData.totalAmount);
}
```

## 🎁 Bonus Features Implemented

- ✅ Razorpay Integration (+10 points)
- ✅ Order History (GET /api/orders/user/{userId}) (+5 points)
- ✅ Order Cancellation (+5 points)
- ✅ Product Search (+5 points)

## 📦 Project Structure

```
src/main/java/com/example/ecommerce/
├── config/                 # Configuration classes
│   ├── PaymentConfig.java
│   ├── RestTemplateConfig.java
│   └── GlobalExceptionHandler.java
├── controller/            # REST Controllers
│   ├── ProductController.java
│   ├── CartController.java
│   ├── OrderController.java
│   └── PaymentController.java
├── dto/                   # Data Transfer Objects
│   ├── CreateProductRequest.java
│   ├── AddToCartRequest.java
│   ├── CreateOrderRequest.java
│   ├── CreatePaymentRequest.java
│   └── PaymentWebhookRequest.java
├── model/                 # Entity Models
│   ├── User.java
│   ├── Product.java
│   ├── CartItem.java
│   ├── Order.java
│   ├── OrderItem.java
│   └── Payment.java
├── repository/            # MongoDB Repositories
│   ├── UserRepository.java
│   ├── ProductRepository.java
│   ├── CartRepository.java
│   ├── OrderRepository.java
│   └── PaymentRepository.java
├── service/               # Business Logic
│   ├── ProductService.java
│   ├── CartService.java
│   ├── OrderService.java
│   └── PaymentService.java
└── webhook/               # Webhook Controllers
    └── PaymentWebhookController.java
```

## 🔒 Security Notes

⚠️ **For Production:**
- Add authentication/authorization (Spring Security)
- Implement webhook signature verification
- Use HTTPS for all endpoints
- Store sensitive credentials in environment variables
- Add rate limiting
- Implement proper validation and sanitization

## 📄 License

This project is for educational purposes.

## 👥 Contributors

- Harsha Shetty

## 🆘 Support

For issues and questions:
1. Check troubleshooting section
2. Review API documentation
3. Check MongoDB connection
4. Verify payment configuration
