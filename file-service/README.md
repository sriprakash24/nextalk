# NexTalk — File Service

Module 7 of the NexTalk platform. Handles multipart file uploads, stores them
on the local filesystem, and serves them back for download.

- Port: **8085**
- Base package: `com.nextalk.fileservice`
- Upload directory: `./uploads/` (created automatically on startup, relative to wherever you run the jar from)
- Max file size: 10MB
- Allowed types: `jpg, jpeg, png, gif, webp, pdf, docx, txt`

## 1. Start Eureka

Discovery-server (Module 1) must be running at `http://localhost:8761` before you start this service.

## 2. Run the service

```bash
cd file-service
mvn spring-boot:run
```

It starts on `http://localhost:8085` and registers with Eureka as `FILE-SERVICE`.

The `uploads/` folder is created next to wherever you run the command from
(e.g. inside `file-service/` if you run it from there). Change
`nextalk.file.upload-dir` in `application.yml` if you want it somewhere else.

## 3. How it works

1. React uploads a file via `POST /api/files/upload` (multipart/form-data, field name `file`).
2. File Service validates the extension and size, generates a fresh UUID filename (keeps the original extension), and saves it to `uploads/`.
3. It returns `{ fileUrl, fileName, fileType, fileSize }` — `fileUrl` looks like `http://localhost:8085/api/files/<uuid>.png`.
4. Chat Service (Module 4) stores that `fileUrl` string as the message content, same as any text message.
5. Anyone with the URL can `GET` it to view/download the file — images are served `inline` (renders in the browser), documents are served as `attachment` (triggers a download).

## 4. Test the endpoints

```bash
# Upload a file
curl -X POST http://localhost:8085/api/files/upload \
  -F "file=@/path/to/photo.png"

# Response:
# {"fileUrl":"http://localhost:8085/api/files/9f2b3c4d-....png","fileName":"9f2b3c4d-....png","fileType":"png","fileSize":48213}

# Download it (use the fileName from the response above)
curl -O http://localhost:8085/api/files/9f2b3c4d-....png

# View it directly in a browser
open http://localhost:8085/api/files/9f2b3c4d-....png

# Delete it
curl -X DELETE http://localhost:8085/api/files/9f2b3c4d-....png
```

## Run with Docker

```bash
docker build -t nextalk/file-service .
docker run -p 8085:8085 -v $(pwd)/uploads:/app/uploads nextalk/file-service
```

Mounting `./uploads` as a volume means files survive container restarts —
without it, everything is lost when the container is removed.

## Security notes

- `DELETE /api/files/{fileName}` is unauthenticated at this layer by design —
  the spec calls it "admin only," so put the actual role check in front of it
  at the API Gateway (Module 3b) before exposing this service publicly.
- File names from clients are never trusted directly: the original filename
  is stripped down to just its extension, and every stored/served file gets
  a fresh UUID name. Path traversal attempts (`../../etc/passwd`) are
  rejected because the resolved path is checked against the upload directory.
- Type checking here is extension-based only (matches the spec). For a real
  production system, pair this with content-sniffing (e.g. checking magic
  bytes) so a `.exe` renamed to `.png` can't slip through.

## Troubleshooting

- **413 Payload Too Large** → file is over 10MB. Adjust `spring.servlet.multipart.max-file-size` and `nextalk.file.max-size-bytes` together if you need a higher limit.
- **400 "File type .xyz is not allowed"** → extension isn't in the allow-list. Add it to `nextalk.file.allowed-extensions` in `application.yml`.
- **404 on download** → double check you're using the exact `fileName` returned by the upload response (it's a UUID, not the original filename).
