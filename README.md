# upload-file-tencent

POC: Java 8 + Spring Boot + Maven backend, fronted by Kong API Gateway, issuing
pre-signed URLs for direct browser-to-Tencent-COS uploads.

Flow (matches the sequence diagram):

1. `POST /api/files/upload-url` — client asks for a pre-signed COS PUT URL.
   Backend validates metadata, generates an object key, and returns a
   pre-signed URL (no DB write yet).
2. Client `PUT`s the file bytes directly to Tencent COS using that URL.
   The file never passes through Kong or the Java backend.
3. `POST /api/files/complete` — client tells the backend the upload is done.
   Backend calls COS `HEAD` to verify the object exists, then persists file
   metadata in the database.

All `/api/files/*` traffic goes through Kong first (`http://localhost:8000`),
which forwards to the Java backend running on the host machine.

## Components

- **Kong** — runs in Docker (DB-less / declarative config), the only thing in
  `docker-compose.yml`. Proxies `/api/files/*` to the Java app on the host.
- **Java backend** — Spring Boot 2.7 (Java 8), run locally from IntelliJ
  (or `mvn spring-boot:run`), listening on port 8080.
- **Database** — embedded H2 file DB (`./data/upload-file-tencent.mv.db`),
  no separate container needed for this POC.
- **Tencent COS** — object storage; backend uses the Tencent COS Java SDK to
  generate pre-signed URLs and verify uploaded objects.

## Prerequisites

- JDK 8
- Maven 3.6+ (or use IntelliJ's bundled Maven)
- Docker + Docker Compose
- A Tencent Cloud COS bucket, plus a SecretId/SecretKey with COS permissions

## 1. Configure Tencent COS credentials

Copy [.env.example](.env.example) to `.env` and fill in real values, or set
the same variables as environment variables before starting the Java app (in
IntelliJ: Run Configuration → Environment variables):

```
COS_SECRET_ID=your-secret-id
COS_SECRET_KEY=your-secret-key
COS_REGION=ap-guangzhou
COS_BUCKET_NAME=your-bucket-name-appid
```

Never commit real credentials — `.env` is gitignored, and `application.yml`
only reads these from env vars, defaulting to empty strings.

## 2. Start Kong (Docker)

```bash
docker-compose up -d
```

This starts Kong in DB-less mode using the declarative config at
[kong/kong.yml](kong/kong.yml):

- Proxy: `http://localhost:8000`
- Admin API: `http://localhost:8001`
- Route `/api/files/*` -> `http://host.docker.internal:8080` (the Java app
  on your host machine)
- `key-auth` plugin enabled, with a demo consumer:
  - header: `apikey: local-dev-api-key-12345`

Verify Kong is up:

```bash
curl http://localhost:8001/status
```

## 3. Run the Java backend (IntelliJ)

Open the project in IntelliJ as a Maven project, set the env vars above on
the run configuration for `UploadFileTencentApplication`, and run it. It
starts on `http://localhost:8080`.

You can also run it from the terminal:

```bash
mvn spring-boot:run
```

## 4. Try the flow through Kong

### Option A: Postman

Import both files from [postman/](postman/) into Postman:

- `upload-file-tencent.postman_collection.json`
- `upload-file-tencent.postman_environment.json` (select it as the active
  environment)

Run the requests in order — **1. Health Check**, **2. Create Upload URL**,
**3. Upload File to COS**, **4. Complete Upload**. Request 2's test script
automatically saves `uploadUrl` and `objectKey` from the response into the
environment, so requests 3 and 4 pick them up automatically. For request 3,
open its Body tab and attach a local file before sending.

### Option B: curl

Health check (through Kong, with the API key):

```bash
curl http://localhost:8000/api/files/health \
  -H "apikey: local-dev-api-key-12345"
```

Step 1 — request a pre-signed upload URL:

```bash
curl -X POST http://localhost:8000/api/files/upload-url \
  -H "apikey: local-dev-api-key-12345" \
  -H "Content-Type: application/json" \
  -d '{
        "fileName": "sample.png",
        "contentType": "image/png",
        "fileSize": 10485760
      }'
```

Response:

```json
{
  "uploadUrl": "https://your-bucket.cos.ap-guangzhou.myqcloud.com/2026/09/10/....png?...",
  "objectKey": "2026/09/10/xxxxxxxx-sample.png",
  "httpMethod": "PUT",
  "expiresAt": "2026-09-10T10:30:00Z"
}
```

Step 2 — upload the file bytes directly to COS (bypasses Kong and the
backend entirely):

```bash
curl -X PUT "<uploadUrl from previous step>" \
  -H "Content-Type: image/png" \
  --upload-file ./sample.png
```

Step 3 — confirm the upload:

```bash
curl -X POST http://localhost:8000/api/files/complete \
  -H "apikey: local-dev-api-key-12345" \
  -H "Content-Type: application/json" \
  -d '{ "objectKey": "2026/09/10/xxxxxxxx-sample.png" }'
```

The backend calls COS to verify the object exists, then stores the file
metadata row. You can inspect it via the H2 console at
`http://localhost:8080/h2-console`
(JDBC URL: `jdbc:h2:file:./data/upload-file-tencent`, user `sa`, empty
password).

## Stopping Kong

```bash
docker-compose down
```
