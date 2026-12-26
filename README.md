# 🔐 CryptGuard Vault - Cryptographic Password Manager

A secure, full-stack password management application with **end-to-end encryption** built using Java Spring Boot and vanilla JavaScript.

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.16-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

## 🌟 Features

### Security
- 🔒 **End-to-End Encryption**: AES-256-GCM encryption performed client-side
- 🔑 **Zero-Knowledge Architecture**: Server never sees plaintext passwords
- 🛡️ **PBKDF2 Key Derivation**: 100,000+ iterations with user-specific salt
- 🎯 **JWT Authentication**: Secure token-based authentication
- 📝 **Security Audit Logging**: Comprehensive activity tracking
- ⚡ **Session Management**: Secure user session handling

### Frontend
- 💎 **Modern UI/UX**: Premium dark theme with glassmorphism design
- 📱 **Fully Responsive**: Works on desktop, tablet, and mobile
- 🎨 **100% Vanilla JavaScript**: No frameworks - just HTML, CSS, and JavaScript
- ⚡ **Client-Side Encryption**: Web Crypto API for encryption/decryption
- 🔍 **Real-Time Search**: Instant filtering of password entries
- 📂 **Category Organization**: Organize passwords by category

### Backend
- 🚀 **Spring Boot**: Robust Java backend
- 🗄️ **MySQL Database**: Reliable data persistence
- 🔄 **Flyway Migrations**: Database version control
- 🔐 **Spring Security**: Industry-standard security framework
- 📊 **RESTful APIs**: Clean, documented API endpoints
- ✅ **Input Validation**: Comprehensive validation with Jakarta Validation

## 📸 Screenshots

### Landing Page
Modern, professional landing page with feature showcase and security highlights.

### Dashboard
Real-time statistics, quick actions, and recent password overview.

### Password Vault
Grid view of all passwords with search, filter, and CRUD operations.

## 🏗️ Architecture

### Technology Stack

**Backend:**
- Java 21
- Spring Boot 3.5.16
- Spring Security 6.6
- Spring Data JPA / Hibernate 6.6
- MySQL 8.0
- Flyway Database Migrations
- JWT (JSON Web Tokens)
- BCrypt Password Hashing

**Frontend:**
- HTML5
- CSS3 (Custom Properties, Flexbox, Grid)
- Vanilla JavaScript (ES6+)
- Web Crypto API (AES-256-GCM)

**Security:**
- AES-256-GCM for password encryption
- PBKDF2WithHmacSHA256 for key derivation
- JWT for authentication
- BCrypt for master password hashing
- Content Security Policy (CSP)
- CORS configuration

### Project Structure

```
cryptguard-vault/
├── src/
│   ├── main/
│   │   ├── java/com/cryptguard/vault/
│   │   │   ├── config/           # Security, JPA, Web configuration
│   │   │   ├── controller/       # REST API controllers
│   │   │   ├── dto/              # Data Transfer Objects
│   │   │   ├── entity/           # JPA entities
│   │   │   ├── exception/        # Custom exceptions & handlers
│   │   │   ├── repository/       # Spring Data JPA repositories
│   │   │   ├── security/         # JWT, filters, user details
│   │   │   └── service/          # Business logic
│   │   └── resources/
│   │       ├── db/migration/     # Flyway SQL migrations
│   │       ├── static/           # Frontend (HTML, CSS, JS)
│   │       │   ├── css/
│   │       │   ├── js/
│   │       │   ├── index.html
│   │       │   ├── login.html
│   │       │   ├── register.html
│   │       │   ├── dashboard.html
│   │       │   └── vault.html
│   │       └── application.properties
│   └── test/                      # Unit and integration tests
├── docs/                          # Documentation and reports
├── pom.xml                        # Maven dependencies
├── .gitignore
└── README.md
```

## 🚀 Getting Started

### Prerequisites

- **Java 21** or higher
- **Maven 3.9+**
- **MySQL 8.0+**
- **Git**

### Installation

#### 1. Clone the Repository

```bash
git clone https://github.com/AKSHAI0426/cryptguard-vault.git
cd cryptguard-vault
```

#### 2. Create MySQL Database

```sql
CREATE DATABASE cryptguard_vault CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER 'cryptguard_app'@'localhost' IDENTIFIED BY 'your_secure_password';
GRANT ALL PRIVILEGES ON cryptguard_vault.* TO 'cryptguard_app'@'localhost';
FLUSH PRIVILEGES;
```

#### 3. Configure Environment Variables

Create a `.env` file in the project root:

```properties
# Database Configuration
DB_URL=jdbc:mysql://localhost:3306/cryptguard_vault?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8
DB_USERNAME=cryptguard_app
DB_PASSWORD=your_secure_password
DB_POOL_MAX_SIZE=10
DB_POOL_MIN_IDLE=2

# JWT Configuration (Generate a secure 256-bit Base64 key)
JWT_SECRET=your_base64_encoded_secret_key_here
JWT_ISSUER=cryptguard-vault
JWT_ACCESS_EXPIRATION_MS=900000
JWT_REFRESH_EXPIRATION_MS=604800000

# Session Configuration
SESSION_TIMEOUT_MS=604800000

# Server Configuration
SERVER_PORT=8080

# CORS Configuration (comma-separated origins)
APP_CORS_ALLOWED_ORIGINS=http://localhost:8080,http://127.0.0.1:8080

# Cryptographic Configuration
CRYPTO_KDF_ITERATIONS=100000
```

**Generate JWT Secret:**
```bash
# Linux/Mac
openssl rand -base64 32

# Windows PowerShell
[Convert]::ToBase64String((1..32 | ForEach-Object { Get-Random -Minimum 0 -Maximum 256 }))
```

#### 4. Build the Project

```bash
mvn clean install
```

#### 5. Run the Application

```bash
mvn spring-boot:run
```

The application will start at `http://localhost:8080`

### First-Time Setup

1. Navigate to `http://localhost:8080`
2. Click "Get Started" or "Register"
3. Create your account with:
   - Full Name
   - Email Address
   - Master Password (min 10 chars, uppercase, lowercase, digit, special char)
4. Login with your credentials
5. Start adding passwords!

## 📖 Usage

### Adding a Password

1. Navigate to the **Vault** page
2. Click **"Add Password"**
3. Fill in the form:
   - **Title** (required): e.g., "Gmail Account"
   - **Website URL** (optional): e.g., "https://gmail.com"
   - **Username** (required): e.g., "user@example.com"
   - **Password** (required): Your account password
   - **Category** (optional): Email, Social, Banking, Work, Shopping, Other
   - **Notes** (optional): Additional information
4. Click **"Save Password"**
5. Password is **automatically encrypted** before being sent to the server

### Viewing a Password

1. Click on any password entry in the vault
2. Password is displayed as dots (••••••••)
3. Click the **eye icon** to reveal the password
4. Password is **automatically decrypted** using your master password
5. Click the **copy icon** to copy username or password to clipboard

### Editing a Password

1. Click on a password entry
2. Click the **"Edit"** button
3. Update any fields
4. Click **"Save"**
5. Password is re-encrypted with a new random IV

### Deleting a Password

1. Click on a password entry
2. Click the **"Delete"** button
3. Confirm deletion
4. Entry is permanently removed

## 🔐 Security Details

### Encryption Flow

#### Client-Side (Browser)
1. User enters password: `MySecretPassword123!`
2. Derive encryption key using PBKDF2:
   - Master password + User email (salt)
   - 100,000 iterations
   - SHA-256 hash function
   - Output: AES-256 key
3. Generate random 12-byte IV (Initialization Vector)
4. Encrypt password with AES-256-GCM
5. Convert ciphertext and IV to Base64
6. Send to backend:
   ```json
   {
     "encryptedPassword": "base64EncodedCiphertext...",
     "encryptionIv": "base64EncodedIV..."
   }
   ```

#### Server-Side (Backend)
1. Receive encrypted data
2. Validate request structure
3. Store encrypted password in database
4. **Never decrypt** - server cannot access plaintext

### What the Server Knows
- ❌ Plain passwords: **NO**
- ❌ Master password: **NO**
- ❌ Encryption key: **NO**
- ✅ Encrypted ciphertext: **YES** (but cannot decrypt)
- ✅ Initialization vectors: **YES** (but useless without key)
- ✅ Usernames and titles: **YES** (not encrypted - not sensitive)

### Zero-Knowledge Architecture

**Zero-knowledge** means the server has **zero knowledge** of your plaintext passwords:
- Master password never transmitted
- Encryption/decryption happens only in browser
- Server stores only encrypted data
- Only you can decrypt your passwords

## 🛠️ API Documentation

### Authentication Endpoints

#### Register User
```http
POST /api/auth/register
Content-Type: application/json

{
  "fullName": "John Doe",
  "email": "john@example.com",
  "password": "SecurePass123!"
}
```

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "john@example.com",
  "password": "SecurePass123!"
}
```

**Response:**
```json
{
  "tokenType": "Bearer",
  "accessToken": "eyJhbGc...",
  "expiresIn": 900,
  "refreshToken": "refresh_token_here",
  "user": {
    "id": 1,
    "fullName": "John Doe",
    "email": "john@example.com",
    "role": "ROLE_USER",
    "accountStatus": "ACTIVE"
  }
}
```

### Vault Endpoints (Require Authentication)

#### List Password Entries
```http
GET /api/vault/entries?page=0&size=20&search=gmail&category=Email
Authorization: Bearer {accessToken}
```

#### Create Entry
```http
POST /api/vault/entries
Authorization: Bearer {accessToken}
Content-Type: application/json

{
  "title": "Gmail Account",
  "websiteUrl": "https://gmail.com",
  "username": "user@gmail.com",
  "encryptedPassword": "base64EncodedCiphertext...",
  "encryptionIv": "base64EncodedIV...",
  "category": "Email",
  "notes": "Personal email account"
}
```

#### Update Entry
```http
PUT /api/vault/entries/{id}
Authorization: Bearer {accessToken}
Content-Type: application/json

{
  "title": "Updated Title",
  "websiteUrl": "https://example.com",
  "username": "newuser@example.com",
  "encryptedPassword": "newBase64Ciphertext...",
  "encryptionIv": "newBase64IV...",
  "category": "Work",
  "notes": "Updated notes"
}
```

#### Delete Entry
```http
DELETE /api/vault/entries/{id}
Authorization: Bearer {accessToken}
```

## 🧪 Testing

### Run Tests
```bash
mvn test
```

### Manual Testing
1. Open `http://localhost:8080`
2. Register a new account
3. Add a password
4. View the password (verify decryption works)
5. Edit the password
6. Delete the password
7. Test search and filter
8. Test logout and login

## 📦 Deployment

### Build for Production

```bash
mvn clean package -DskipTests
```

The JAR file will be in `target/cryptguard-vault-1.0.0.jar`

### Run in Production

```bash
java -jar target/cryptguard-vault-1.0.0.jar
```

**Production Checklist:**
- [ ] Use strong JWT secret (32+ bytes, Base64-encoded)
- [ ] Configure secure database credentials
- [ ] Enable HTTPS/TLS
- [ ] Set appropriate CORS origins
- [ ] Configure proper logging
- [ ] Set up database backups
- [ ] Enable monitoring and alerting
- [ ] Review security headers
- [ ] Test disaster recovery

## 🤝 Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👨‍💻 Author

**Akshai Kannaa**
- GitHub: [@AKSHAI0426](https://github.com/AKSHAI0426)
- Repository: [cryptguard-vault](https://github.com/AKSHAI0426/cryptguard-vault)

## 🙏 Acknowledgments

- Spring Boot Team for the excellent framework
- Mozilla for Web Crypto API documentation
- All contributors and testers

## 📞 Support

For issues, questions, or suggestions:
- Open an [Issue](https://github.com/AKSHAI0426/cryptguard-vault/issues)
- Check existing [Documentation](docs/)

## 🗺️ Roadmap

### Planned Features
- [ ] Password generator UI with customizable options
- [ ] Password health dashboard (weak/reused password detection)
- [ ] Two-factor authentication (TOTP)
- [ ] Biometric authentication (WebAuthn)
- [ ] Secure notes (encrypted text storage)
- [ ] File attachments (encrypted file storage)
- [ ] Password sharing between users
- [ ] Import/Export functionality
- [ ] Browser extension
- [ ] Mobile app (React Native)
- [ ] Offline mode with service worker
- [ ] Dark/Light theme toggle
- [ ] Multi-language support

---

**⚠️ Security Notice:**

This is a password manager that handles sensitive data. While it implements industry-standard encryption and security practices, **always use strong master passwords** and **never share your master password** with anyone. Consider this for educational purposes or personal use. For enterprise deployments, conduct a thorough security audit.

---

Made with ❤️ by [Akshai Kannaa](https://github.com/AKSHAI0426)
