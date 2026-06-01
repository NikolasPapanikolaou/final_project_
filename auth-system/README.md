# Auth System – Spring Boot JWT / OAuth2-style

## Architecture

```
Company  ──(owns)──▶  AppUser
   │                     │
   └── refresh_tokens ◀──┘
```

## Quick start (H2 / in-memory)

```bash
cd auth-system
mvn spring-boot:run
# H2 console: http://localhost:8080/h2-console
```

## Quick start (PostgreSQL)

```bash
docker-compose up -d          # starts postgres on :5432
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

Set `JWT_SECRET` env var to a Base64-encoded 256-bit string in production.

---

## Endpoints

### Auth (public)

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/auth/company/register` | Register new company → returns token pair |
| POST | `/api/auth/company/login` | Company login |
| POST | `/api/auth/user/login` | User login |
| POST | `/api/auth/refresh` | Revive / refresh access token |
| POST | `/api/auth/logout` | Invalidate refresh token |

### Company (ROLE_COMPANY)

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/companies/me` | Get own company profile |
| PUT | `/api/companies/me` | Update company name / email |
| DELETE | `/api/companies/me` | Delete company + all users |
| POST | `/api/companies/me/users` | Create a user |
| GET | `/api/companies/me/users` | List all users |
| GET | `/api/companies/me/users/{userId}` | Get specific user |
| PUT | `/api/companies/me/users/{userId}` | Update user email |
| DELETE | `/api/companies/me/users/{userId}` | Delete user |

### User self-service (ROLE_USER)

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/users/me` | Get own profile |
| DELETE | `/api/users/me` | Delete own account |
| PUT | `/api/users/me/password` | Change own password |

---

## Token flow

```
POST /api/auth/company/login
  → { access_token, refresh_token, expires_in: 900 }

POST /api/auth/refresh   { refreshToken: "<token>" }
  → { access_token, refresh_token }   # old refresh token is rotated

Authorization: Bearer <access_token>
```

- Access token TTL: **15 minutes**  
- Refresh token TTL: **30 days** (stored in DB, rotated on each use)  
- Deleting a user/company revokes all their refresh tokens immediately.

---

## Security rules

- Only `ROLE_COMPANY` can create / update / delete users.
- A company can only manage users that belong to its own `company_id`.
- `ROLE_USER` can only delete themselves and change their own password.
- All other endpoints require a valid Bearer token.
