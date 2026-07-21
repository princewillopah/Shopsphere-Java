# ShopSphere — JAVA

**Status: implemented.** Java (Spring Boot) rewrite of the ShopSphere e-commerce app.

This is a full conversion of the original Node/Express + MongoDB app into a
production-oriented Java stack, plus the same React frontend adapted to be
**host-independent**.

```
JAVA/
├── backend/     Spring Boot 3 API (Java 17, PostgreSQL, S3, JWT) — see backend/README.md
└── frontend/    React + Vite SPA, decoupled from the backend (build-time VITE_API_URL)
```

## Design decisions

| Area | Original (Node) | This version (Java) |
|---|---|---|
| Language | Node/Express | **Java 17 + Spring Boot 3.3** |
| Database | MongoDB | **PostgreSQL** (JPA + Flyway migrations) |
| Auth | JWT in httpOnly cookie | **JWT `Authorization: Bearer`** (cross-origin friendly) |
| Images | local `/uploads` disk | **AWS S3** (absolute URLs), `StorageService` abstraction |
| Frontend coupling | proxy / `localhost:5000` | **`VITE_API_URL`** only — deployable to S3/Netlify |
| Hosting | — | **EC2 + systemd** (Docker deferred) |
| IDs | Mongo ObjectId | UUID, exposed as `_id` for API compatibility |

The REST contract (`_id`, `isAdmin`, image = absolute URL, endpoint paths) is
preserved so the React app changes are minimal.

## Run it

- **Backend:** see [`backend/README.md`](backend/README.md) — build with Maven, run the
  JAR on EC2 via systemd, backed by RDS Postgres + an S3 bucket.
- **Frontend:** set `VITE_API_URL` (see [`frontend/.env.example`](frontend/.env.example)),
  then `npm install && npm run build`; deploy the `dist/` output to S3/CloudFront/Netlify.

## Not included yet (by request)

- Dockerfiles / container build (to be added later).
- CI/CD, IaC (Terraform/Ansible), observability.

