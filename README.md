# E-commerce Full Stack Application

A modern full-stack e-commerce platform built with **Spring Boot** backend and **React + Vite** frontend.

## 🏗️ Project Structure

```
EcommerceWebsite3/
├── backend/                    # Spring Boot REST API
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/ecommerce/app/
│   │   │   │   ├── config/          # Security, CORS, Data initialization
│   │   │   │   ├── controller/      # REST API endpoints
│   │   │   │   ├── dto/             # Data Transfer Objects
│   │   │   │   ├── entity/          # JPA entities
│   │   │   │   ├── exception/       # Exception handling
│   │   │   │   ├── repository/      # Data access layer
│   │   │   │   ├── security/        # JWT authentication
│   │   │   │   └── service/         # Business logic
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/
│   ├── pom.xml
│   └── README.md
├── frontend/                   # React + TypeScript + Vite
│   ├── src/
│   ├── public/
│   ├── package.json
│   ├── vite.config.ts
│   └── tsconfig.json
├── data/                       # H2 database files (gitignored)
├── postman/                    # API test collections
├── docker-compose.yml          # Local development orchestration
└── README.md                   # This file
```

## 🚀 Tech Stack

### Backend
- **Java 17**
- **Spring Boot 3.2.0**
  - Spring Web
  - Spring Data JPA
  - Spring Security
- **H2 Database** (file-based)
- **JWT Authentication** (jsonwebtoken 0.11.5)
- **Maven** (build tool)

### Frontend
- **React 18**
- **TypeScript**
- **Vite** (build tool & dev server)
- **Modern React patterns** (hooks, functional components)

## ⚙️ Prerequisites

- **Java 17+** ([Download](https://adoptium.net/))
- **Node.js 18+** and **npm** ([Download](https://nodejs.org/))
- **Maven 3.8+** (or use included wrapper)
- **Git**

## 🛠️ Getting Started

### Option 1: Manual Setup (Development)

#### 1. Clone the repository
```bash
git clone <repository-url>
cd EcommerceWebsite3
```

#### 2. Backend Setup
```bash
# Navigate to backend
cd backend

# Copy example properties
cp src/main/resources/application.properties.example src/main/resources/application.properties

# Edit application.properties and set your JWT secret
# jwt.secret=YOUR_VERY_SECRET_KEY_HERE_MAKE_IT_LONG_AND_SECURE

# Run the backend (port 8082)
./mvnw spring-boot:run

# Or on Windows
mvnw.cmd spring-boot:run
```

Backend will start at: `http://localhost:8082`

#### 3. Frontend Setup (in a new terminal)
```bash
# Navigate to frontend
cd frontend

# Install dependencies
npm install

# Copy environment variables
cp .env.example .env

# Start the dev server (port 5173)
npm run dev
```

Frontend will start at: `http://localhost:5173`

### Option 2: Docker Compose (Recommended)

```bash
# Start both backend and frontend
docker-compose up

# Or run in detached mode
docker-compose up -d

# Stop all services
docker-compose down
```

## 📡 API Documentation

The backend API runs on `http://localhost:8082` with the following endpoints:

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login and get JWT token
- `POST /api/auth/register-admin` - Register admin (requires ADMIN role)
- `POST /api/auth/unlock` - Unlock user account (requires ADMIN role)
- `POST /api/auth/invalidate-all-tokens` - Invalidate all JWT tokens (requires ADMIN role)

### Products
- `GET /api/products` - Get all products
- `GET /api/products/{id}` - Get product by ID
- `POST /api/products` - Create product (requires ADMIN role)
- `PUT /api/products/{id}` - Update product (requires ADMIN role)
- `DELETE /api/products/{id}` - Delete product (requires ADMIN role)

### Cart
- `GET /api/user/cart` - Get user's cart (requires authentication)
- `POST /api/user/cart/add` - Add item to cart (requires authentication)
- `PUT /api/user/cart/items/{cartItemId}` - Update cart item quantity (requires authentication)
- `DELETE /api/user/cart/items/{cartItemId}` - Remove item from cart (requires authentication)

### Admin
- `GET /api/admin/users` - Get all users (requires ADMIN role)

### Testing
- `GET /api/test/public` - Public test endpoint
- `GET /api/test/user` - User test endpoint (requires authentication)
- `GET /api/test/admin` - Admin test endpoint (requires ADMIN role)

**Postman Collection**: Import from `postman/` directory for pre-configured API tests.

## 🔑 Authentication

This application uses **JWT (JSON Web Tokens)** for authentication:

1. Register or login to receive a JWT token
2. Include the token in subsequent requests:
   ```
   Authorization: Bearer <your-jwt-token>
   ```
3. Tokens expire after 24 hours (configurable in `application.properties`)

### Default Test Users

After starting the backend, test users are automatically created:

| Username | Password | Role  |
|----------|----------|-------|
| admin    | admin123 | ADMIN |
| user     | user123  | USER  |

## 🗄️ Database

- **Type**: H2 (embedded, file-based)
- **Location**: `./data/ecommerce_db.mv.db`
- **Console**: `http://localhost:8082/h2-console`
  - JDBC URL: `jdbc:h2:file:../data/ecommerce_db`
  - Username: `sa`
  - Password: (empty)

## 🔧 Development

### Backend Development
```bash
cd backend

# Run with hot reload
./mvnw spring-boot:run

# Run tests
./mvnw test

# Build JAR
./mvnw clean package

# Run the built JAR
java -jar target/ecommerce-app-1.0.0.jar
```

### Frontend Development
```bash
cd frontend

# Run dev server with hot reload
npm run dev

# Build for production
npm run build

# Preview production build
npm run preview

# Lint code
npm run lint
```

## 🌐 CORS Configuration

CORS is configured to allow requests from:
- `http://localhost:5173` (Vite dev server)
- `http://localhost:3000` (Alternative dev port)

To modify allowed origins, edit: `backend/src/main/java/com/ecommerce/app/config/CorsConfig.java`

## 📦 Building for Production

### Backend
```bash
cd backend
./mvnw clean package
# JAR file: target/ecommerce-app-1.0.0.jar
```

### Frontend
```bash
cd frontend
npm run build
# Output: frontend/dist/
```

## 🐳 Docker Deployment

See `docker-compose.yml` for service orchestration. Customize as needed for your deployment environment.

## 📝 Environment Variables

### Backend (`backend/src/main/resources/application.properties`)
- `server.port` - Server port (default: 8082)
- `jwt.secret` - JWT signing key (CHANGE IN PRODUCTION!)
- `jwt.expiration` - Token expiration time in ms (default: 86400000 = 24h)

### Frontend (`frontend/.env`)
- `VITE_API_URL` - Backend API URL (default: http://localhost:8082)

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is for educational purposes.

## 🆘 Troubleshooting

### Backend won't start
- Ensure Java 17+ is installed: `java -version`
- Check if port 8082 is available
- Verify database path in `application.properties`

### Frontend won't start
- Ensure Node.js 18+ is installed: `node -version`
- Delete `node_modules/` and run `npm install` again
- Check if port 5173 is available

### CORS errors
- Verify backend CORS configuration includes your frontend URL
- Check that frontend is using correct API URL in `.env`

### Database issues
- Delete `data/` folder to reset database
- Check H2 console at `http://localhost:8082/h2-console`

## 📚 Additional Documentation

- **Backend Details**: See `backend/README.md`
- **API Tests**: Postman collection in `postman/` directory
- **Frontend Setup**: See `frontend/README.md`

---

**Built with ❤️ using Spring Boot and React**
