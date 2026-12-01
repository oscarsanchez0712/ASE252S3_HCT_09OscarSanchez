# Competency API - TRACK 3 | TSW | Software Web Workshop

REST API to manage **Competencies**, built with Spring Boot 3, SQL Server, Swagger (OpenAPI) and Postman.

## Requirements covered

| # | Requirement | Endpoint |
|---|-------------|----------|
| 1 | Register and edit a record | `POST /api/competencies` · `PUT /api/competencies/{id}` |
| 2 | Delete and restore a record (soft delete) | `DELETE /api/competencies/{id}` · `GET /api/competencies/deleted` · `PATCH /api/competencies/{id}/restore` |
| 3 | Import CSV and/or Excel (10+ records) | `POST /api/competencies/import` (form-data, key `file`) |
| 4 | Export PDF (10+ records) | `GET /api/competencies/export/pdf` |
| 5 | Export Excel (10+ records) | `GET /api/competencies/export/excel` |

Extra: `GET /api/competencies` (list active) and `GET /api/competencies/{id}`.

## Tech stack
Java 17 · Spring Boot 3.2 · Spring Data JPA · SQL Server 2022 · springdoc-openapi (Swagger UI) · Apache Commons CSV · Apache POI (Excel) · OpenPDF (PDF) · Docker

## Data model - `competencies`

| Column | Type | Notes |
|--------|------|-------|
| id | BIGINT identity | PK |
| code | VARCHAR(20) | unique, e.g. `COMP-001` |
| name | VARCHAR(150) | required |
| description | VARCHAR(500) | optional |
| area | VARCHAR(100) | required |
| level | VARCHAR(20) | `BASIC`, `INTERMEDIATE`, `ADVANCED` |
| deleted | BIT | soft-delete flag |
| deleted_at | DATETIME | set when deleted, cleared on restore |
| created_at / updated_at | DATETIME | automatic |

The table is created automatically by Hibernate (`ddl-auto=update`).

## Run it

### Option A - Docker (everything)
```bash
docker compose up --build
```
SQL Server starts, the `competency_db` database is created automatically and the API is available at http://localhost:8080.

### Option B - Local (SQL Server in Docker + API in your IDE)
```bash
docker compose up -d sqlserver      # wait until it is "healthy"
mvn spring-boot:run                 # or run CompetencyApplication from IntelliJ / VS Code
```
Default connection: `localhost:1433`, user `sa`, password `YourStrong@Passw0rd`, database `competency_db`
(change them in `application.properties` or with the env vars `DB_URL`, `DB_USER`, `DB_PASSWORD`).

Swagger UI: **http://localhost:8080/swagger-ui.html** · OpenAPI JSON: http://localhost:8080/v3/api-docs

## Testing in Swagger (step by step)
1. **Import first** so you have 10+ records: `POST /api/competencies/import` -> choose `sample-data/competencies.csv` (12 records). You can also import `sample-data/competencies.xlsx` (10 more records).
2. **Register**: `POST /api/competencies` with
```json
{
  "code": "COMP-900",
  "name": "Creativity",
  "description": "Generates original ideas and innovative solutions.",
  "area": "Cognitive Skills",
  "level": "INTERMEDIATE"
}
```
3. **Edit**: `PUT /api/competencies/1` with changed values.
4. **Delete**: `DELETE /api/competencies/1` -> it disappears from `GET /api/competencies` and appears in `GET /api/competencies/deleted`.
5. **Restore**: `PATCH /api/competencies/1/restore`.
6. **Export**: open `/api/competencies/export/pdf` and `/api/competencies/export/excel` (in Swagger use *Download file*; in Postman use *Send and Download*).

## Testing in Postman
Import `postman/Competency-API.postman_collection.json`. The variable `baseUrl` is `http://localhost:8080`. In the import request, select the file in *Body > form-data > file*.

## Import file format
Header row (case-insensitive): `code,name,description,area,level`

```csv
code,name,description,area,level
COMP-001,Critical Thinking,Ability to analyze information objectively.,Cognitive Skills,ADVANCED
```
The response reports how many rows were imported / skipped and why (duplicate code, invalid level, missing field).

## Error handling
| Code | When |
|------|------|
| 400 | validation errors, bad file, invalid level |
| 404 | competency not found |
| 409 | duplicate code, deleting an already-deleted record, restoring a non-deleted record |

## GitHub delivery (own branch)
Branch name format: `ASE252S3_HCT_##NombreApellido` (replace `##` with your number/list order and use your name).

```bash
git init
git add .
git commit -m "feat: competency CRUD with soft delete, import and export"
git branch -M ASE252S3_HCT_##NombreApellido
git remote add origin <your-repository-url>
git push -u origin ASE252S3_HCT_##NombreApellido
```

## Project structure
```
src/main/java/com/hct/competency
├── config/       OpenApiConfig
├── controller/   CompetencyController
├── dto/          CompetencyRequest, CompetencyResponse, ImportResult
├── exception/    custom exceptions + GlobalExceptionHandler
├── model/        Competency, Level
├── repository/   CompetencyRepository
└── service/      CompetencyService, ImportService, ExportService
sample-data/      competencies.csv, competencies.xlsx
postman/          Competency-API.postman_collection.json
```
