# Auth Service API Specification

This document details the API endpoints for the Authentication Service, mapping directly to the requirements defined in `USE_CASES.md`.

## 1. Authentication & Token Management (Public/Common)

### 1.1 Login
- **Endpoint:** `POST /auth/login`
- **Description:** Authenticate user credentials and issue Access & Refresh tokens.
- **Request Body:**
  ```json
  {
    "username": "admin01",
    "password": "securePassword123"
  }
  ```
- **Response (200 OK):**
  ```json
  {
    "access_token": "eyJ...",
    "refresh_token": "rt_...",
    "expires_in": 3600,
    "user": {
        "id": "u-123",
        "username": "admin01",
        "role": "ADMIN",
        "mfa_enabled": true
    }
  }
  ```
- **Errors:** `401 Unauthorized`, `403 Forbidden` (Locked).

### 1.2 Refresh Token
- **Endpoint:** `POST /auth/refresh`
- **Description:** Get a new Access Token using a valid Refresh Token.

### 1.3 Logout (Standard)
- **Endpoint:** `POST /auth/logout`
- **Description:** Invalidate the caller's Refresh Token.

---

## 2. Admin User Management Constraints
*These endpoints require `ADMIN` role.*

### 2.1 Reset Password (Force Change)
*Maps to: **UC-ADM-004 Reset Password User***
- **Endpoint:** `POST /auth/admin/users/{userId}/reset-password`
- **Description:** Admin manually resets a user's password to a temp value and flags account to force change on next login.
- **Response (200 OK):**
  ```json
  {
    "status": "SUCCESS",
    "message": "Password reset. User must change on next login.",
    "temp_password": "generatedTempPass123!" // Returned locally or sent via secure channel
  }
  ```

### 2.2 Unlock User Account
*Maps to: **UC-ADM-008 Unlock Akun User***
- **Endpoint:** `POST /auth/admin/users/{userId}/unlock`
- **Description:** Unlocks an account frozen by brute-force protection logic (failed login attempts).
- **Response (200 OK):**
  ```json
  {
    "status": "UNLOCKED",
    "message": "User account unlocked. Failed attempt counter reset."
  }
  ```

---

## 3. Session & Security Management
*Maps to: **UC-ADM-009, UC-ADM-010, UC-ADM-007***

### 3.1 List Active Sessions
*Maps to: **UC-ADM-009 Lihat Sesi Aktif***
- **Endpoint:** `GET /auth/admin/sessions`
- **Query Params:** `?role=FINANCE` (Optional filter)
- **Description:** Retrieve list of active user sessions from Redis/Database.
- **Response (200 OK):**
  ```json
  {
    "sessions": [
      {
        "session_id": "sess-abc-123",
        "user_id": "u-456",
        "username": "finance01",
        "ip_address": "192.168.1.50",
        "login_time": "2026-01-08T10:00:00Z",
        "last_activity": "2026-01-08T10:30:00Z"
      }
    ]
  }
  ```

### 3.2 Force Logout (Kill Session)
*Maps to: **UC-ADM-010 Paksa Logout User***
- **Endpoint:** `DELETE /auth/admin/sessions/{sessionId}`
- **Description:** Revoke a specific session token immediately.
- **Response (200 OK):** `{"message": "Session terminated"}`

### 3.3 Update Security Config
*Maps to: **UC-ADM-007 Kelola Timeout Sesi** & **UC-ADM-005 Konfigurasi 2FA***
- **Endpoint:** `PUT /auth/admin/config`
- **Description:** Update global security settings.
- **Request Body:**
  ```json
  {
    "session_timeout_minutes": 15,
    "mfa_policy": "ENFORCED_FOR_SENSITIVE_ROLES", // or "GLOBAL"
    "mfa_allowed_methods": ["TOTP", "EMAIL"]
  }
  ```

---

## 4. MFA Flows (User Side)
*Support for: **UC-ADM-005***

### 4.1 Verify MFA
- **Endpoint:** `POST /auth/mfa/verify`
- **Description:** Submit TOTP code to complete login or step-up authentication.
