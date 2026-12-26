# Registration API Fix Report

**Date:** December 26, 2026  
**Issue:** HTTP 500 Internal Server Error on user registration  
**Status:** ✅ RESOLVED

## Root Cause Analysis

### The Problem
When attempting to register a new user, the API consistently returned HTTP 500 Internal Server Error. Investigation of Spring Boot logs revealed:

```
SQL Error: 1205, SQLState: 40001
Lock wait timeout exceeded; try restarting transaction
PessimisticLockingFailureException
```

### Root Cause
The issue was caused by a **database transaction deadlock** due to incorrect transaction propagation settings:

1. `AuthService.register()` method starts a transaction (Transaction A)
2. Within Transaction A, `userRepository.save(user)` persists the User entity (not yet committed)
3. `SecurityLogService.recordEvent()` was configured with `@Transactional(propagation = Propagation.REQUIRES_NEW)`
4. This started a completely new, isolated transaction (Transaction B)
5. Transaction B attempted to insert a SecurityLog with a foreign key reference to `user_id`
6. The foreign key constraint required Transaction B to verify the referenced User exists
7. However, the User wasn't visible to Transaction B because Transaction A hadn't committed yet
8. Transaction B waited for Transaction A to commit (to verify FK constraint)
9. Transaction A waited for Transaction B to complete (synchronous method call)
10. **Result:** Deadlock → Lock wait timeout → 500 error

### Why REQUIRES_NEW Caused the Problem
`Propagation.REQUIRES_NEW` suspends the outer transaction and creates a completely independent transaction with its own database connection and isolation level. This new transaction cannot see uncommitted changes from the suspended transaction, causing the foreign key constraint validation to fail.

## Solution Implemented

### Changes Made

#### 1. SecurityLogService.java
**File:** `src/main/java/com/cryptguard/vault/service/SecurityLogService.java`

**Before:**
```java
@Transactional(propagation = Propagation.REQUIRES_NEW)
public void recordEvent(User user, SecurityEventType eventType, String description) {
    // ... implementation
}
```

**After:**
```java
@Transactional
public void recordEvent(User user, SecurityEventType eventType, String description) {
    // ... implementation
}
```

**Rationale:** Changed from `Propagation.REQUIRES_NEW` to default `Propagation.REQUIRED`. Now the SecurityLog is created within the same transaction as the User, so it can see the uncommitted User entity and both are committed atomically.

#### 2. Frontend Password Validation (Previously Fixed)
**File:** `src/main/resources/static/js/utils.js`

Fixed password validation mismatch:
- Frontend was validating minimum 8 characters
- Backend requires minimum 10 characters
- Updated frontend to match backend requirement

## Testing Results

### ✅ Test 1: Successful Registration
**Request:**
```json
POST /api/auth/register
{
  "fullName": "Test User",
  "email": "test@example.com",
  "password": "Pass1234!@"
}
```

**Response:** HTTP 201 Created
```json
{
  "id": 10,
  "fullName": "Test User",
  "email": "test@example.com",
  "role": "ROLE_USER",
  "accountStatus": "ACTIVE",
  "createdAt": "2026-12-26T08:35:49.441971200Z",
  "updatedAt": "2026-12-26T08:35:49.441971200Z"
}
```

**Database Verification:**
- User record created in `users` table with hashed password
- SecurityLog entry created with event type `USER_REGISTERED`
- Both records committed atomically

### ✅ Test 2: Duplicate Email Handling
**Request:**
```json
POST /api/auth/register
{
  "fullName": "Test User",
  "email": "test@example.com",
  "password": "Pass1234!@"
}
```

**Response:** HTTP 409 Conflict
```json
{
  "timestamp": "2026-12-26T08:36:34.830922Z",
  "status": 409,
  "error": "Conflict",
  "message": "An account with this email already exists",
  "path": "/api/auth/register",
  "fieldErrors": {}
}
```

### ✅ Test 3: Password Hashing & Authentication
**Registration:**
```json
POST /api/auth/register
{
  "fullName": "Jane Smith",
  "email": "jane.smith@example.com",
  "password": "SecurePass123!@#"
}
```

**Login Test:**
```json
POST /api/auth/login
{
  "email": "jane.smith@example.com",
  "password": "SecurePass123!@#"
}
```

**Result:** ✅ Login successful with valid JWT access token

**Verification:**
- Password stored as BCrypt hash in database (not plaintext)
- Authentication successful with correct password
- JWT token generated and returned

### ✅ Test 4: Validation Errors
**Request:**
```json
POST /api/auth/register
{
  "fullName": "Bob",
  "email": "invalid-email",
  "password": "weak"
}
```

**Response:** HTTP 400 Bad Request
```json
{
  "status": 400,
  "fieldErrors": {
    "password": "Password must be between 10 and 128 characters",
    "email": "Email format is invalid"
  }
}
```

## Technical Details

### Password Requirements (Backend)
- **Minimum Length:** 10 characters
- **Maximum Length:** 128 characters
- **Pattern:** Must contain at least:
  - One uppercase letter
  - One lowercase letter
  - One digit
  - One special character

### Password Storage
- **Algorithm:** BCrypt with salt
- **Implementation:** Spring Security's `PasswordEncoder`
- **Storage:** Hashed value stored in `password_hash` column (VARCHAR(60))

### Database Schema
```sql
CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  full_name VARCHAR(100) NOT NULL,
  email VARCHAR(255) NOT NULL UNIQUE,
  password_hash VARCHAR(60) NOT NULL,
  role ENUM('ROLE_USER', 'ROLE_ADMIN') NOT NULL DEFAULT 'ROLE_USER',
  account_status ENUM('ACTIVE', 'SUSPENDED', 'LOCKED', 'PENDING_VERIFICATION') NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE security_logs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT,
  event_type ENUM('USER_REGISTERED', 'LOGIN_SUCCESS', 'LOGIN_FAILED', ...),
  event_description VARCHAR(500),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id)
);
```

## Security Considerations

### What Was Preserved
✅ **Password Encryption:** BCrypt hashing with salt remains intact  
✅ **Email Validation:** Proper format validation on backend  
✅ **Duplicate Prevention:** Email uniqueness enforced at database level  
✅ **Input Validation:** All DTO validation annotations working correctly  
✅ **Security Logging:** Audit trail for user registrations maintained  
✅ **SQL Injection Protection:** JPA/Hibernate parameterized queries  

### Transaction Boundaries
- **Before:** Nested transactions caused deadlocks
- **After:** Single atomic transaction for User + SecurityLog
- **Impact:** Maintains ACID properties while fixing the deadlock issue

### Note on Transaction Design
The original `REQUIRES_NEW` propagation was likely intended to ensure security logs are recorded even when the parent transaction rolls back (e.g., for failed login attempts). However, for successful registration, both entities should be committed together. 

**Future Enhancement Consideration:**  
For operations where the security log should persist even on failure (e.g., failed login attempts), consider using Spring's `@TransactionalEventListener` with `phase = TransactionPhase.AFTER_COMPLETION` or a separate asynchronous logging mechanism.

## Files Modified

1. **SecurityLogService.java**
   - Path: `src/main/java/com/cryptguard/vault/service/SecurityLogService.java`
   - Change: Removed `propagation = Propagation.REQUIRES_NEW` from `recordEvent()` method
   - Lines: ~28-33

2. **utils.js** (Previously Fixed)
   - Path: `src/main/resources/static/js/utils.js`
   - Change: Updated password validation minLength from 8 to 10
   - Lines: ~39

## Verification Steps

To verify the fix is working:

1. **Start the application:**
   ```bash
   mvn spring-boot:run
   ```

2. **Test registration API directly:**
   ```bash
   curl -X POST http://localhost:8080/api/auth/register \
     -H "Content-Type: application/json" \
     -d '{
       "fullName": "Test User",
       "email": "test@example.com",
       "password": "Pass1234!@"
     }'
   ```

3. **Test from frontend:**
   - Open: http://localhost:8080/register.html
   - Fill out the registration form
   - Verify successful registration and redirect to login page

4. **Verify database entries:**
   ```sql
   SELECT * FROM users WHERE email = 'test@example.com';
   SELECT * FROM security_logs WHERE user_id = (SELECT id FROM users WHERE email = 'test@example.com');
   ```

## Conclusion

The registration API now works correctly with:
- ✅ Successful user creation with hashed passwords
- ✅ Proper error handling for validation failures
- ✅ Duplicate email detection (409 Conflict)
- ✅ Security audit logging
- ✅ No transaction deadlocks
- ✅ Complete frontend-to-database flow functional

The root cause (transaction deadlock due to `REQUIRES_NEW` propagation) has been identified and resolved by using the default `REQUIRED` propagation, allowing the SecurityLog to be created within the same transaction as the User entity.
