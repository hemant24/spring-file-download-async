# File Download Demo (Spring Boot 3.5.6 + PostgreSQL)

This sample project demonstrates downloading a large dataset from PostgreSQL using two approaches in Spring Boot 3:

- **Sync download** using the servlet API (`HttpServletResponse.getWriter`).
- **Async/streaming download** using `StreamingResponseBody` and a JPA `Stream` (cursor-style) query.

The data is stored in PostgreSQL, seeded with many rows on application startup.

## Project structure

- `src/main/java/com/example/filedownload/FileDownloadApplication.java`
  - Spring Boot main class.
- `src/main/java/com/example/filedownload/model/DataRecord.java`
  - JPA entity mapped to the `data_records` table.
- `src/main/java/com/example/filedownload/repository/DataRecordRepository.java`
  - JPA repository with a `Stream<DataRecord>` method for streaming.
- `src/main/java/com/example/filedownload/config/DataInitializer.java`
  - Seeds the database with many `DataRecord` rows on startup.
- `src/main/java/com/example/filedownload/service/DataExportService.java`
  - Contains CSV export logic for both sync and streaming approaches.
- `src/main/java/com/example/filedownload/web/DownloadController.java`
  - Exposes the HTTP endpoints for sync and async downloads, plus the index page.
- `src/main/resources/static/index.html`
  - Simple UI with two buttons for sync and async downloads.
- `src/main/resources/application.yml`
  - Spring Boot configuration (datasource, JPA, server port).
- `docker-compose.yml`
  - PostgreSQL instance used by the application.

## Requirements

- Java 17+
- Maven 3+
- Docker + Docker Compose (for running PostgreSQL)
- Optionally `psql` if you want to inspect the database manually.

## Running PostgreSQL with Docker Compose

From the project root (`file-download` directory):

```bash
docker-compose up -d
```

This starts a PostgreSQL container with:

- Host: `localhost`
- Port: `5432`
- Database: `filedb`
- User: `fileuser`
- Password: `filepass`

These match the settings in `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/filedb
    username: fileuser
    password: filepass
```

If you want to use a different Postgres instance (e.g., Postgres 13 running elsewhere), adjust the `url`, `username`, and `password` accordingly.

## Building and running the application

1. **Build & run with Maven**

   ```bash
   mvn spring-boot:run
   ```

2. **Database seeding**

   On first startup, `DataInitializer` checks if `data_records` is empty. If so, it inserts many `DataRecord` rows in batches. You can adjust the volume in
   `DataInitializer`:

   ```java
   int total = 10_000; // number of records to create
   int batchSize = 1000; // batch insert size
   ```

   The app uses `ddl-auto: update`, so the table will be created automatically if it does not exist.

## Endpoints

### 1. UI page

- `GET /`
- Serves `index.html` from `src/main/resources/static/`.
- Contains two buttons:
  - **Sync Download** → `/download/sync`
  - **Async Download** → `/download/async`

Open in your browser:

```text
http://localhost:8080/
```

### 2. Sync download (servlet writer)

- `GET /download/sync`
- Handler: `DownloadController.downloadSync`
- Sets `Content-Type: text/csv` and `Content-Disposition` headers.
- Uses `HttpServletResponse.getWriter()` to write the CSV.
- Reads data from PostgreSQL using paged `findAll(PageRequest)` calls in `DataExportService.writeAllSync`.

This is the classic blocking servlet approach. The request thread writes the entire response.

### 3. Async / streaming download (StreamingResponseBody)

- `GET /download/async`
- Handler: `DownloadController.downloadAsync`
- Returns a `StreamingResponseBody` lambda.
- Inside the lambda:
  - Wraps the output stream in a `Writer`.
  - Writes the CSV header.
  - Calls `DataExportService.writeAllStreamed`.

`writeAllStreamed` uses a JPA `Stream<DataRecord>` method
(`DataRecordRepository.streamAllByOrderById`) inside a `@Transactional(readOnly = true)` method. This allows rows to be retrieved and written to the HTTP response progressively (cursor-like behavior) instead of loading everything in memory at once.

The streaming work may run on a different thread than the initial request thread, depending on your Spring MVC async configuration. The controller logs thread names to `System.out` for demonstration.

## Inspecting the database with psql

If you have `psql` installed on your host, you can connect to the Dockerized PostgreSQL instance:

```bash
psql -h localhost -p 5432 -U fileuser -d filedb
```

When prompted for a password, enter:

```text
filepass
```

Useful commands inside `psql`:

```sql
\dt                   -- list tables
SELECT COUNT(*) FROM data_records;   -- number of rows
SELECT * FROM data_records LIMIT 5;  -- sample rows
```

Alternatively, you can run `psql` inside the container:

```bash
docker-compose exec postgres psql -U fileuser -d filedb
```

## Customizing the demo

- Increase `total` rows or `generateContent` length in `DataInitializer` to simulate larger datasets.
- Adjust `pageSize` in `DataExportService.writeAllSync` to experiment with different batch sizes.
- Change CSV format in `DataExportService.formatRecord` to match your real schema.
- Switch to `log.info(...)` instead of `System.out.println(...)` for production-style logging.
