# kowebflux-lib

This file provides guidance to Claude Code when working with the kowebflux-lib module.

## Module Overview

**kowebflux-lib** is a Kotlin-based Spring WebFlux reactive library providing essential utilities and components for building reactive web applications. This module offers:

- Reactive Excel generation with memory-efficient streaming
- File upload management (local filesystem and AWS S3)
- JWT authentication with WebFlux integration
- Global exception handling with RFC 9457 compliance
- Kotlin Coroutines-based suspend function APIs

## Technology Stack

- **Language**: Kotlin 1.9.25
- **Spring Boot**: 3.5.5
- **Spring WebFlux**: Reactive web framework
- **Kotlin Coroutines**: Asynchronous programming with suspend functions
- **AWS SDK v2**: S3AsyncClient for reactive S3 operations
- **Apache POI**: Excel file generation (SXSSF for streaming)
- **JWT**: Token-based authentication
- **Build Tool**: Maven

## Configuration Activation

All features in this module are **opt-in** and controlled via `application.yml` configuration. Each feature requires explicit activation with `enabled: true`.

### 1. Reactive Excel Configuration

```yaml
comm-on:
  reactive:
    excel:
      enabled: true  # Required to activate Excel functionality
```

**Registered Beans**:
- `StreamingExcelGenerator`: Core Excel generation logic using SXSSFWorkbook
- `ReactiveExcelWriter`: Main API for Excel file creation with suspend functions

**Configuration Class**: `ReactiveExcelAutoConfiguration`

---

### 2. Reactive File Upload Configuration

```yaml
comm-on:
  reactive:
    upload:
      enabled: true           # Required to activate upload functionality
      upload-root: /uploads   # Root directory for file storage (default: /uploads)
      uploader-type: file     # "file" for local filesystem, "s3" for AWS S3 (default: file)
      s3:
        region: ap-northeast-2           # AWS region
        access-key: your-access-key      # Optional: AWS access key (uses default credentials if omitted)
        secret-key: your-secret-key      # Optional: AWS secret key
        endpoint-url: https://custom.s3  # Optional: Custom S3 endpoint URL
```

**Registered Beans** (conditional based on `uploader-type`):
- `ReactiveFileUploader`: Local filesystem uploader (when `uploader-type: file`)
- `ReactiveS3Uploader`: AWS S3 uploader (when `uploader-type: s3`)
- `S3AsyncClient`: AWS S3 async client (when `uploader-type: s3`)

**Configuration Class**: `ReactiveUploadAutoConfiguration`

**Important**:
- When `uploader-type` is not specified, defaults to `file` (local filesystem)
- When `uploader-type: s3`, the S3AsyncClient bean is automatically created
- S3 credentials: Uses AWS default credentials chain if `access-key` and `secret-key` are not provided

---

### 3. WebFlux Configuration

```yaml
comm-on:
  reactive:
    webflux-config:
      enabled: true  # Required to activate WebFlux configuration

jwt:
  secretkey: your-jwt-secret-key  # Required for JWT authentication
```

**Registered Beans**:
- `JwtProvider`: JWT token provider for authentication
- `JwtAuthorizationArgumentResolver`: Custom argument resolver for `@JwtAuthorization` annotation

**Configuration Class**: `WebfluxAutoConfiguration`

**Important**: This configuration also requires `@ConditionalOnWebApplication(type = REACTIVE)` - only activates in reactive web applications.

---

### 4. Reactive Exception Handler Configuration

```yaml
comm-on:
  reactive:
    exception-handler:
      enabled: true  # Required to activate global exception handling
```

**Registered Beans**:
- `ReactiveGlobalExceptionHandler`: Global exception handler with RFC 9457 ProblemDetail support

**Configuration Class**: `ReactiveExceptionAutoConfiguration`

**Features**:
- RFC 9457 (Problem Details for HTTP APIs) compliant error responses
- Suspend function-based handlers for reactive environments
- Comprehensive exception coverage (IllegalArgumentException, IllegalStateException, WebExchangeBindException, etc.)

---

## Package Structure

### 1. `com.idrsys.reactive.config`
**Purpose**: Spring Boot auto-configuration and bean registration

**Main Classes**:
- `ReactiveExcelAutoConfiguration` + `ReactiveExcelProperties`
- `ReactiveUploadAutoConfiguration` + `ReactiveUploadProperties`
- `WebfluxAutoConfiguration` + `WebfluxProperties`
- `ReactiveExceptionAutoConfiguration` + `ReactiveExceptionProperties`

**Pattern**: All configurations use `@ConfigurationProperties` with properties classes defined as data classes within the same file.

---

### 2. `com.idrsys.reactive.excel`
**Purpose**: Memory-efficient reactive Excel file generation

**Main Classes/Interfaces**:
- `ReactiveExcelWriter` (interface): Main API with suspend functions
  - `generateExcel(Flow<T>, KClass<T>, filename): Flow<DataBuffer>`
  - `generateExcel(Collection<T>, KClass<T>, filename): Flow<DataBuffer>`
- `DefaultReactiveExcelWriter`: Default implementation
- `StreamingExcelGenerator`: Core Excel generation using SXSSFWorkbook (100 rows in memory)
- `ExcelMetadata` (data class): Excel file metadata
- `ServerResponseExtensions.kt`: Extension functions for ServerResponse
  - `ServerResponse.BodyBuilder.excel()`: Create Excel response from Flow or Collection
  - `excelOk()`: Shortcut for `ServerResponse.ok().excel()`

**Key Features**:
- Memory-efficient streaming with SXSSF (keeps only 100 rows in memory)
- Automatic header rendering from class properties
- Type-safe cell value conversion (Number, Boolean, Date, String)
- Auto-sizing columns

---

### 3. `com.idrsys.reactive.exception`
**Purpose**: RFC 9457 compliant global exception handling

**Main Classes**:
- `ReactiveGlobalExceptionHandler`: `@RestControllerAdvice` with suspend function handlers
- `ProblemDetailExtensions.kt`: Extension functions for ProblemDetail
  - `createProblemDetail()`: Helper to create ProblemDetail
  - `withProperty()`, `withProperties()`: Add custom properties
  - `withFieldErrors()`: Add field validation errors
  - `withTrace()`, `withTimestamp()`, `withPath()`: Add metadata

**Exception Handling**:
- `IllegalArgumentException` → 400 BAD_REQUEST
- `IllegalStateException` → 500 INTERNAL_SERVER_ERROR
- `UserDefinedException` → 500 INTERNAL_SERVER_ERROR (with errorCode)
- `WebExchangeBindException` → 400 BAD_REQUEST (with field errors)
- `Exception` (catch-all) → 500 INTERNAL_SERVER_ERROR

---

### 4. `com.idrsys.reactive.resolver`
**Purpose**: Custom argument resolvers for WebFlux controllers

**Main Classes**:
- `JwtAuthorizationArgumentResolver`: Resolves `@JwtAuthorization` annotated parameters
  - Extracts JWT token from request cookies (accessToken)
  - Validates token and extracts claims
  - Creates `JwtAuthenticationUser` instance
  - Cookie-based token management (removed reissue-token header, uses cookies)

---

### 5. `com.idrsys.reactive.upload`
**Purpose**: Reactive file upload with local filesystem and AWS S3 support

**Main Classes/Interfaces**:

- `ReactiveUploader` (interface): Strategy interface
  - `upload(FilePart, UploadType): AttachedFileDto`
  - `deleteFile(AttachedFileDto): Boolean`
  - `getObject(fullPath, bucketName): Flow<DataBuffer>`

- `ReactiveFileUploader`: Local filesystem implementation
  - UUID-based unique filename generation
  - Non-blocking I/O with Dispatchers.IO
  - Automatic folder creation
  - Streaming download with `Flow<DataBuffer>`

- `ReactiveS3Uploader`: AWS S3 implementation
  - S3AsyncClient with CompletableFuture.await()
  - UUID + timestamp based unique filename
  - ACL support (public-read for public buckets)
  - Custom endpoint URL support
  - Streaming download with `Flow<DataBuffer>`

- `AttachedFileDto` (data class): File metadata DTO with all properties as `val` (immutable)
  - File details: fileDtlSeq, uploadType, filePath, orgFileName, realFileName
  - Metadata: fileExtension, fileSize, mimeType, fileUrl, fileDesc
  - Audit fields: useYn, creater, updater, createDt, updateDt

- `UploadType` (interface): Upload type definition (implement as enum)
  - Properties: name, bucketName, bucketNameWithDelimeter, savedPath, isSecureBucket
  - All properties (not methods) for Kotlin idiom

- `Base64DecodedFilePart`: FilePart implementation for Base64/ByteArray
  - Factory methods: `fromBase64()`, `fromBytes()`
  - Automatic Content-Type detection from file extension
  - Methods: `isEmpty()`, `getSize()`, `getBytes()`, `getContentType()`

- `UploadException` hierarchy:
  - `UploadException`: Base exception
  - `FileUploadException`: Upload failure
  - `FileDeleteException`: Delete failure
  - `FileNotFoundException`: File not found
  - `FileReadException`: File read failure
  - `InvalidFileException`: Invalid file (empty, wrong format)

---

## Auto-Configuration Details

All auto-configurations are registered via:
```
META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports
```

**Registered Auto-Configurations**:
1. `com.idrsys.reactive.config.ReactiveExcelAutoConfiguration`
2. `com.idrsys.reactive.config.ReactiveUploadAutoConfiguration`
3. `com.idrsys.reactive.config.ReactiveExceptionAutoConfiguration`
4. `com.idrsys.reactive.config.WebfluxAutoConfiguration`

**Important Behavior**:
- All configurations have `matchIfMissing = false` at the `@Configuration` level
- This means features are **disabled by default** and require explicit `enabled: true` in configuration
- Bean-level conditions may have `matchIfMissing = true` for default behavior (e.g., default to `file` uploader)

---

## Key Features and Patterns

### 1. Kotlin Idioms
- **Properties over methods**: All interfaces use `val` properties instead of getter methods
  - Kotlin properties automatically compile to Java getters for compatibility
  - Example: `interface UploadType { val name: String }` instead of `getName(): String`
- **Immutable data classes**: All DTOs use `val` properties (not `var`)
- **Suspend functions**: All async operations use suspend functions with Kotlin Coroutines

### 2. Reactive Patterns
- **Flow\<DataBuffer\>**: Used for streaming file content (Excel, file downloads)
- **Suspend functions**: Non-blocking async operations without callbacks
- **Strategy pattern**: ReactiveUploader interface with FileUploader and S3Uploader implementations

### 3. Spring Boot Integration
- **Auto-configuration**: Automatic bean registration via AutoConfiguration.imports
- **Conditional beans**: `@ConditionalOnProperty` for feature toggles
- **Configuration properties**: Type-safe configuration with `@ConfigurationProperties`
- **Extension functions**: Kotlin extensions for Spring classes (ServerResponse, ProblemDetail)

### 4. AWS SDK v2 Integration
- **S3AsyncClient**: Reactive S3 operations with CompletableFuture
- **CompletableFuture.await()**: Convert CompletableFuture to suspend functions
- **Credentials**: Supports both static credentials and AWS default credentials chain

### 5. Memory Efficiency
- **SXSSF**: Streaming Excel generation (only 100 rows in memory at a time)
- **Flow streaming**: Large file uploads/downloads without loading entire file in memory

---

## Development Notes

- **Package isolation**: Uses explicit package names to prevent accidental component scanning
- **Coroutine context**: File I/O operations use `Dispatchers.IO` for blocking operations
- **Error handling**: Comprehensive exception hierarchy for upload operations
- **Type safety**: Kotlin data classes with strong typing throughout
- **Java compatibility**: All public APIs are Java-compatible through Kotlin-Java interop

---

## Related Modules

- **webmvc-lib**: Synchronous file upload implementation (this module is the reactive equivalent)
- **common-lib**: Shared utilities and common functionality

---

## Testing

Run tests for this module:
```bash
cd kowebflux-lib
mvn test
```

Build and install:
```bash
mvn clean install
```
