# Postman API Tests for v1.4 Product System

## 📦 Files
- `Product-System-API-Tests.postman_collection.json` - Complete test collection
- `Product-System-Dev-Environment.postman_environment.json` - Development environment variables

## 🚀 Quick Start

### 1. Import into Postman
1. Open Postman
2. Click **Import** button
3. Drag and drop both JSON files
4. Select the "Product System - Dev Environment" from the environment dropdown

### 2. Start Your Application
```bash
mvn spring-boot:run
```
The app should be running on `http://localhost:8082`

### 3. Run the Tests
Click the **Run Collection** button (or press `Ctrl/Cmd + R`) and watch all tests execute automatically!

## 🧪 Test Coverage

### 11 API Tests Covering:

#### Authentication (Tests 1-2)
- ✅ Admin login (adminDataInit@example.com / admin123)
- ✅ User login (userDataInit@example.com / user123)
- Auto-saves JWT tokens for subsequent requests

#### Public Endpoints (Tests 3-4)
- ✅ GET /api/products - List all active products
- ✅ GET /api/products/{id} - Get product details
- No authentication required

#### Admin CRUD Operations (Tests 5-8)
- ✅ GET /api/admin/products - List all products (including inactive)
- ✅ POST /api/admin/products - Create new product
- ✅ PUT /api/admin/products/{id} - Update product (partial updates)
- ✅ DELETE /api/admin/products/{id} - Soft delete product
- Requires ADMIN role

#### Validation & Security (Tests 9-11)
- ✅ Input validation (missing required fields)
- ✅ Role-based authorization (USER cannot create products)
- ✅ Authentication required (401 for no token)

## 📊 Expected Results

### All Tests Should Pass ✅
- Total: 11 requests
- Passed: 11
- Failed: 0

### What Gets Validated:
- HTTP status codes (200, 201, 400, 401, 403)
- Response structure and data types
- JWT token generation and storage
- Role-based access control
- Soft delete behavior
- Field validation
- DataInitializer test data (5 products)

## 🔧 Environment Variables

The environment file includes:
- `base_url` - API base URL (http://localhost:8082)
- `admin_token` - Auto-populated after admin login
- `user_token` - Auto-populated after user login
- `product_id` - Auto-populated from first product
- `created_product_id` - Auto-populated after creating test product

## 📝 Test Data from DataInitializer

### Test Users:
- **Admin**: adminDataInit@example.com / admin123
- **User**: userDataInit@example.com / user123

### 5 Sample Products:
1. Dell XPS 15 Laptop (Electronics) - $1299.99
2. Cotton Classic T-Shirt (Clothing) - $19.99
3. Spring Boot in Action (Books) - $45.99
4. Premium Coffee Maker (Home & Kitchen) - $89.99
5. Eco-Friendly Yoga Mat (Sports & Outdoors) - $34.99

## 🎯 Running Individual Tests

You can run tests individually in any order, except:
- **Tests 1-2 must run first** (to get authentication tokens)
- **Test 6 must run before 7-8** (creates product to update/delete)

## 🗑️ What is Soft Delete?

**Soft Delete** means marking a record as inactive instead of permanently removing it from the database.

### Hard Delete (Traditional):
```java
productRepository.deleteById(id);  // ❌ Permanently deleted
```

### Soft Delete (Our Approach):
```java
product.setActive(false);  // ✅ Kept in database, marked inactive
productRepository.save(product);
```

### Benefits:
- ✅ **Data Recovery** - Can restore if deleted by mistake
- ✅ **Audit Trail** - Keep history for compliance/reporting
- ✅ **Referential Integrity** - Orders still reference the product
- ✅ **Analytics** - Can analyze deleted products later

### In Our System:
- Public API (`/api/products`) → Returns only `active=true` products
- Admin API (`/api/admin/products`) → Returns ALL products (active + inactive)

## 💡 Tips

1. **Collection Runner**: Use the Collection Runner for automated testing
2. **Monitor Results**: Check the "Test Results" tab for detailed assertions
3. **Variables**: All tokens and IDs are automatically saved and reused
4. **Console Logs**: Check Postman Console (View → Show Postman Console) for debugging
5. **Run in Order**: Tests 1-2 must run first, Test 6 before 7-8
6. **Failures**: If tests fail, check that:
   - Application is running on port 8082
   - Database is initialized with test data
   - Environment "Product System - Dev Environment" is selected in Postman

## 🐛 Troubleshooting

### Connection Refused
- Ensure Spring Boot app is running
- Check port 8082 is not in use

### 401 Unauthorized
- Run login tests first (Tests 1-2)
- Check tokens are saved in environment variables

### 403 Forbidden
- Verify you're using admin_token for admin endpoints
- Check user role in login response

### Empty Product List
- Ensure dev profile is active
- Check DataInitializer ran on startup
- Look for ✓ symbols in application logs

### Variable Not Found Error
**Problem**: Test 7 or 8 shows `{{created_product_id}}` instead of actual ID

**Error**: `/api/admin/products/%7B%7Bcreated_product_id%7D%7D` (401 Unauthorized)

**Cause**: Variable wasn't saved from Test 6

**Solution**:
1. ✅ Select "Product System - Dev Environment" in environment dropdown
2. ✅ Run Test 6 (Create Product) first
3. ✅ Check Postman Console for "✓ Saved created_product_id: X"
4. ✅ Verify variable exists: Environment → created_product_id
5. ✅ Then run Test 7 or 8

**Prevention**: The collection now includes pre-request scripts that will throw a helpful error if Test 6 wasn't run first!

## 📚 Related Tags
This collection tests features from:
- `v1.4-product-system` - Product Management System
- Commits: ef8ef2a, 6534d97, 883b6d3
