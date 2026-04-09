# Marketplace E-Ticaret Platformu

Bu proje, modern bir e-ticaret platformu uygulamasıdır. Spring Boot backend, React frontend ve çeşitli teknolojilerle geliştirilmiştir.

## Özellikler

- Kullanıcı kayıt ve giriş (JWT authentication)
- Ürün listeleme ve arama (Elasticsearch ile)
- Sepet yönetimi
- Sipariş oluşturma
- Gerçek zamanlı bildirimler (WebSocket)
- Rate limiting
- Asenkron mesajlaşma (Kafka)

## Teknik Yapı

### Backend (Spring Boot)

- **Dil:** Java 17
- **Framework:** Spring Boot 4.0.5
- **Veritabanı:** PostgreSQL
- **Arama Motoru:** Elasticsearch 8.17.3
- **Cache:** Redis
- **Message Queue:** Apache Kafka
- **Güvenlik:** Spring Security, JWT
- **WebSocket:** STOMP protokolü
- **Build Tool:** Maven

### Frontend (React)

- **Dil:** TypeScript
- **Framework:** React 19
- **Build Tool:** Vite
- **UI Kütüphanesi:** Lucide React (ikonlar)
- **HTTP Client:** Axios
- **Routing:** React Router DOM
- **WebSocket:** STOMP.js, SockJS

### Mimari

- **Tasarım Deseni:** MVC (Model-View-Controller)
- **Katmanlar:** Controller, Service, Repository, Entity
- **Güvenlik:** JWT tabanlı authentication, role-based authorization
- **Veri Akışı:** RESTful API'ler, WebSocket için real-time communication
- **Asenkron İşlemler:** Kafka ile mesajlaşma
- **Arama:** Elasticsearch ile full-text search

### Veritabanı Şeması

- **User:** Kullanıcı bilgileri
- **Product:** Ürün bilgileri
- **Cart/CartItem:** Sepet ve sepet öğeleri
- **Order/OrderItem:** Sipariş ve sipariş öğeleri

### Docker

Proje, Docker Compose ile containerize edilmiştir:

- PostgreSQL
- Redis
- Kafka
- Elasticsearch

## Kurulum ve Çalıştırma

1. Gereksinimler: Java 17, Node.js, Docker

2. Projeyi klonlayın:
   ```bash
   git clone <repo-url>
   cd marketplace
   ```

3. Backend bağımlılıklarını yükleyin:
   ```bash
   ./mvnw clean install
   ```

4. Frontend bağımlılıklarını yükleyin:
   ```bash
   cd marketplace-ui
   npm install
   ```

5. Docker servislerini başlatın:
   ```bash
   docker-compose up -d
   ```

6. Backend'i çalıştırın:
   ```bash
   ./mvnw spring-boot:run
   ```

7. Frontend'i çalıştırın:
   ```bash
   npm run dev
   ```

Uygulama http://localhost:3000'de çalışacaktır.

## API Dokümantasyonu

Backend, RESTful API sağlar. Ana endpoint'ler:

- `/api/auth/login` - Giriş
- `/api/auth/register` - Kayıt
- `/api/products` - Ürünler
- `/api/cart` - Sepet
- `/api/orders` - Siparişler

## Katkıda Bulunma

1. Fork edin
2. Feature branch oluşturun
3. Commit edin
4. Push edin
5. Pull Request açın

## Lisans

Bu proje MIT lisansı altında lisanslanmıştır.

---

# Marketplace E-Commerce Platform

This project is a modern e-commerce platform application developed with Spring Boot backend, React frontend, and various technologies.

## Features

- User registration and login (JWT authentication)
- Product listing and search (with Elasticsearch)
- Cart management
- Order creation
- Real-time notifications (WebSocket)
- Rate limiting
- Asynchronous messaging (Kafka)

## Technical Architecture

### Backend (Spring Boot)

- **Language:** Java 17
- **Framework:** Spring Boot 4.0.5
- **Database:** PostgreSQL
- **Search Engine:** Elasticsearch 8.17.3
- **Cache:** Redis
- **Message Queue:** Apache Kafka
- **Security:** Spring Security, JWT
- **WebSocket:** STOMP protocol
- **Build Tool:** Maven

### Frontend (React)

- **Language:** TypeScript
- **Framework:** React 19
- **Build Tool:** Vite
- **UI Library:** Lucide React (icons)
- **HTTP Client:** Axios
- **Routing:** React Router DOM
- **WebSocket:** STOMP.js, SockJS

### Architecture

- **Design Pattern:** MVC (Model-View-Controller)
- **Layers:** Controller, Service, Repository, Entity
- **Security:** JWT-based authentication, role-based authorization
- **Data Flow:** RESTful APIs, WebSocket for real-time communication
- **Asynchronous Operations:** Messaging with Kafka
- **Search:** Full-text search with Elasticsearch

### Database Schema

- **User:** User information
- **Product:** Product information
- **Cart/CartItem:** Cart and cart items
- **Order/OrderItem:** Orders and order items

### Docker

The project is containerized with Docker Compose:

- PostgreSQL
- Redis
- Kafka
- Elasticsearch

## Installation and Running

1. Requirements: Java 17, Node.js, Docker

2. Clone the project:
   ```bash
   git clone <repo-url>
   cd marketplace
   ```

3. Install backend dependencies:
   ```bash
   ./mvnw clean install
   ```

4. Install frontend dependencies:
   ```bash
   cd marketplace-ui
   npm install
   ```

5. Start Docker services:
   ```bash
   docker-compose up -d
   ```

6. Run the backend:
   ```bash
   ./mvnw spring-boot:run
   ```

7. Run the frontend:
   ```bash
   npm run dev
   ```

The application will run at http://localhost:3000.

## API Documentation

The backend provides RESTful APIs. Main endpoints:

- `/api/auth/login` - Login
- `/api/auth/register` - Register
- `/api/products` - Products
- `/api/cart` - Cart
- `/api/orders` - Orders

## Contributing

1. Fork it
2. Create your feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## License

This project is licensed under the MIT License.

## API Dokümantasyonu

Backend, RESTful API sağlar. Ana endpoint'ler:

- `/api/auth/login` - Giriş
- `/api/auth/register` - Kayıt
- `/api/products` - Ürünler
- `/api/cart` - Sepet
- `/api/orders` - Siparişler

## Katkıda Bulunma

1. Fork edin
2. Feature branch oluşturun
3. Commit edin
4. Push edin
5. Pull Request açın

## Lisans

Bu proje MIT lisansı altında lisanslanmıştır.