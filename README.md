# MO Butterfly - Missouri Butterfly Survey PWA

Offline-first Progressive Web App for Missouri Master Naturalists butterfly surveys.

## Quick Start

```bash
# 1. Start database
docker-compose up -d

# 2. Backend (terminal 1)
cd backend && ./mvnw spring-boot:run

# 3. Frontend (terminal 2)
cd frontend && npm install && npm start

# 4. Open http://localhost:4200
```

## Database

- PostgreSQL on port 5433
- Database: `mo_butterfly`, User: `butterfly`, Password: `butterfly`
- Adminer UI: http://localhost:8081

## Authentication

```bash
# Register
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","password":"password123"}'

# Login (returns JWT token)
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user@example.com","password":"password123"}'
```

## Offline Workflow Test

1. Login at http://localhost:4200
2. DevTools → Network → Check "Offline"
3. Create survey + observations (note "Pending" status)
4. DevTools → Application → IndexedDB → verify data stored
5. Uncheck "Offline" → watch sync complete
6. Verify data at `/api/surveys`

**Refresh test:** While offline, refresh page. App loads from cache, pending data persists.

## Data Export

```bash
# My surveys (CSV)
curl -H "Authorization: Bearer <token>" \
  "http://localhost:8080/api/export/my-surveys?format=csv" -o data.csv

# Observations with media URLs
curl -H "Authorization: Bearer <token>" \
  "http://localhost:8080/api/export/observations?includeMedia=true" -o obs.csv
```

## Analytics

```bash
# Summary stats
curl -H "Authorization: Bearer <token>" \
  "http://localhost:8080/api/analytics/my/summary"

# Timeseries (weekly buckets)
curl -H "Authorization: Bearer <token>" \
  "http://localhost:8080/api/analytics/my/timeseries?bucket=week"
```

## Testing

```bash
# Create test database
docker exec -it mo-butterfly-db psql -U butterfly -c "CREATE DATABASE mo_butterfly_test;"

# Run tests
cd backend && ./mvnw test -Dspring.profiles.active=test
```

## Production Build

```bash
# Backend
cd backend && ./mvnw -DskipTests clean package

# Frontend
cd frontend && npm run build -- --configuration=production
```

## PWA Install

- **Chrome/Edge**: Click install icon in address bar
- **iOS Safari**: Share → Add to Home Screen
- **Android Chrome**: Menu → Add to Home Screen

## API Reference

| Endpoint | Description |
|----------|-------------|
| POST /api/auth/register | Register user |
| POST /api/auth/login | Login, get JWT |
| GET /api/surveys | List surveys |
| POST /api/surveys | Create survey |
| GET /api/export/my-surveys | Export data |
| GET /api/analytics/my/summary | Dashboard stats |

Swagger UI: http://localhost:8080/swagger-ui.html
