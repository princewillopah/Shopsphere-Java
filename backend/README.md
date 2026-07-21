# ShopSphere Backend — Java (Spring Boot)

Production-grade REST API for ShopSphere, rewritten from the original Node/Express
app. Runs as a plain JAR on an **EC2 instance** (no Docker yet), backed by
**PostgreSQL (RDS)** and **AWS S3** for images.

## Stack

| Concern | Choice |
|---|---|
| Language / runtime | Java 17 |
| Framework | Spring Boot 3.3 (Web, Data JPA, Security, Validation, Actuator) |
| Database | PostgreSQL, schema managed by **Flyway** |
| Auth | Stateless **JWT** (`Authorization: Bearer`), BCrypt passwords |
| Image storage | **AWS S3** (via `StorageService` abstraction) |
| Build | Maven → single executable JAR |
| Docs | OpenAPI / Swagger UI at `/swagger-ui.html` |

## Architecture

```
React SPA (hosted separately: S3/CloudFront/Netlify)
        │  HTTPS + Authorization: Bearer <JWT>
        ▼
Spring Boot API (systemd unit on EC2, port 5000)
        ├── PostgreSQL (RDS)          — users, products, orders, reviews
        └── AWS S3                    — product images (returns absolute URLs)
```

The frontend is **fully decoupled**: it talks to the API only via the build-time
`VITE_API_URL`, and images are absolute S3/CloudFront URLs returned by the API.

## What changed vs. the Node version

- **MongoDB → PostgreSQL** (JPA entities + Flyway migration `V1__init_schema.sql`).
- **Cookie JWT → Bearer JWT** so the SPA can be hosted cross-origin.
- **Local `/uploads` disk → S3.** `Product.image` now stores an absolute URL.
- **Server-side order total** is recomputed (anti-tampering) instead of trusting the client.
- Added: bean validation, global JSON error handler, Actuator health/metrics,
  Swagger, role-based access control, IAM-role credentials (no static keys).

## Prerequisites

- JDK 17+ and Maven 3.9+
- A PostgreSQL database (RDS recommended)
- An S3 bucket for images, and an **EC2 instance IAM role** granting
  `s3:PutObject` (+ `s3:GetObject` if you serve via presigned URLs) on that bucket
- (Optional) CloudFront distribution in front of the bucket

## Configuration

All config is read from environment variables — see [`.env.example`](.env.example).
Nothing sensitive is committed. Key variables:

| Variable | Purpose |
|---|---|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | PostgreSQL connection |
| `JWT_SECRET` | HMAC secret, **≥ 32 chars** (app fails fast if missing) |
| `CORS_ALLOWED_ORIGINS` | Comma-separated frontend origins, or `*` |
| `S3_BUCKET`, `AWS_REGION`, `S3_KEY_PREFIX` | Image storage |
| `S3_PUBLIC_BASE_URL` | Optional CloudFront/custom domain for image URLs |
| `SEED_ADMIN_EMAIL`, `SEED_ADMIN_PASSWORD` | Optional first admin |

> On EC2, AWS credentials come from the **instance IAM role** — do not set
> access keys.

## Build & run

```bash
# Build the executable jar
mvn clean package            # -> target/shopsphere-backend.jar

# Run locally (env vars must be set, e.g. via an exported .env)
JWT_SECRET="$(openssl rand -base64 48)" \
DB_URL=jdbc:postgresql://localhost:5432/shopsphere \
DB_USERNAME=shopsphere DB_PASSWORD=secret \
S3_BUCKET=my-bucket AWS_REGION=us-east-1 \
java -jar target/shopsphere-backend.jar
```

Flyway creates the schema on first start; the seeder inserts sample products (and
an admin if `SEED_ADMIN_PASSWORD` is set).

## Deploy on EC2 (systemd, no Docker)

```bash
# 1. Install a JRE
sudo apt-get update && sudo apt-get install -y openjdk-17-jre-headless

# 2. Create a service user and dirs
sudo useradd --system --no-create-home shopsphere
sudo mkdir -p /opt/shopsphere /etc/shopsphere

# 3. Copy the jar and env file
sudo cp target/shopsphere-backend.jar /opt/shopsphere/
sudo cp .env.example /etc/shopsphere/backend.env   # then EDIT with real values
sudo chown -R shopsphere:shopsphere /opt/shopsphere
sudo chmod 600 /etc/shopsphere/backend.env

# 4. Install the unit and start
sudo cp deploy/shopsphere-backend.service /etc/systemd/system/
sudo systemctl daemon-reload
sudo systemctl enable --now shopsphere-backend
sudo systemctl status shopsphere-backend
curl http://localhost:5000/health
```

Put an Nginx reverse proxy (TLS) in front for production, or expose via an ALB.

## API summary

| Method | Path | Auth |
|---|---|---|
| POST | `/api/users/signup` · `/api/users/login` | public |
| GET | `/api/users/profile` | user |
| GET | `/api/products` · `/api/products/{id}` | public |
| POST/PUT/DELETE | `/api/products` · `/api/products/{id}` | admin (multipart) |
| POST | `/api/orders` · GET `/api/orders/myorders` | user |
| POST | `/api/reviews/{productId}` | user |
| GET | `/api/reviews/product/{productId}` | public |
| GET | `/api/admin/stats` · `/users` · `/products` | admin |
| DELETE | `/api/admin/users/{id}` | admin |
| GET | `/health` · `/api/health` · `/actuator/health` | public |

Swagger UI: `http://<host>:5000/swagger-ui.html`

## Security notes

- JWT is signed with HS256; keep `JWT_SECRET` in a secrets manager in real prod.
- The SPA stores the JWT in `localStorage` (the standard trade-off for a
  decoupled cross-origin SPA). Mitigate with short token lifetimes + strict CSP.
- AWS access uses the EC2 instance role — no long-lived keys.
