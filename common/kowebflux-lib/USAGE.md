# kowebflux-lib Usage Guide

This guide provides practical examples for using kowebflux-lib features in your reactive Spring WebFlux application.

## Table of Contents

1. [Excel Generation](#excel-generation)
2. [File Upload - Local Filesystem](#file-upload---local-filesystem)
3. [File Upload - AWS S3](#file-upload---aws-s3)
4. [JWT Authentication](#jwt-authentication)
5. [Exception Handling](#exception-handling)

---

## Excel Generation

### 1. Configuration

```yaml
comm-on:
  reactive:
    excel:
      enabled: true
```

### 2. Basic Excel Generation

```kotlin
import com.idrsys.reactive.excel.ReactiveExcelWriter
import com.idrsys.reactive.excel.excelOk
import org.springframework.web.reactive.function.server.*
import kotlinx.coroutines.flow.flowOf

@RestController
class ExcelController(
    private val reactiveExcelWriter: ReactiveExcelWriter
) {

    // Example with Collection
    @GetMapping("/download/users")
    suspend fun downloadUsers(): ServerResponse {
        val users = listOf(
            User(1, "John Doe", "john@example.com", 30),
            User(2, "Jane Smith", "jane@example.com", 25),
            User(3, "Bob Johnson", "bob@example.com", 35)
        )

        return excelOk(users, User::class, "users.xlsx")
    }

    // Example with Flow (for large datasets)
    @GetMapping("/download/users-stream")
    suspend fun downloadUsersStream(): ServerResponse {
        val userFlow = userRepository.findAllAsFlow() // Returns Flow<User>

        return excelOk(userFlow, User::class, "users.xlsx")
    }
}

data class User(
    val id: Long,
    val name: String,
    val email: String,
    val age: Int
)
```

### 3. Using ReactiveExcelWriter Directly

```kotlin
suspend fun generateExcelFile(): Flow<DataBuffer> {
    val products = flowOf(
        Product(1, "Laptop", 1200.00),
        Product(2, "Mouse", 25.00),
        Product(3, "Keyboard", 75.00)
    )

    return reactiveExcelWriter.generateExcel(
        dataFlow = products,
        clazz = Product::class,
        filename = "products.xlsx"
    )
}
```

### 4. Custom ServerResponse

```kotlin
@GetMapping("/custom-excel")
suspend fun customExcelResponse(): ServerResponse {
    val data = getMyData()

    return ServerResponse.ok()
        .contentType(MediaType.APPLICATION_OCTET_STREAM)
        .header("Content-Disposition", "attachment; filename=\"report.xlsx\"")
        .excel(data, MyData::class, "report.xlsx")
}
```

---

## File Upload - Local Filesystem

### 1. Configuration

```yaml
comm-on:
  reactive:
    upload:
      enabled: true
      upload-root: /var/app/uploads  # or /uploads
      sub-paths:
        key1: 저장path
        key2: 저장path
      uploader-type: file
```

### 2. Define Upload Type

```kotlin
import com.idrsys.reactive.upload.UploadType

enum class MyUploadType : UploadType {
    PROFILE_IMAGE {
        override val name = "profile-image"
        override val bucketName = ""
        override val bucketNameWithDelimeter = ""
        override val savedPath = "profiles"
        override val isSecureBucket = false
    },
    DOCUMENT {
        override val name = "document"
        override val bucketName = ""
        override val bucketNameWithDelimeter = ""
        override val savedPath = "documents"
        override val isSecureBucket = false
    }
}
```

### 3. Upload File

```kotlin
import com.idrsys.reactive.upload.ReactiveUploader
import com.idrsys.reactive.upload.AttachedFileDto
import org.springframework.http.codec.multipart.FilePart

@RestController
@RequestMapping("/api/files")
class FileUploadController(
    private val reactiveUploader: ReactiveUploader
) {

    @PostMapping("/upload")
    suspend fun uploadFile(@RequestPart("file") filePart: FilePart): AttachedFileDto {
        return reactiveUploader.upload(filePart, MyUploadType.DOCUMENT)
    }

    @PostMapping("/upload-profile")
    suspend fun uploadProfileImage(@RequestPart("image") imagePart: FilePart): Map<String, Any> {
        val fileDto = reactiveUploader.upload(imagePart, MyUploadType.PROFILE_IMAGE)

        return mapOf(
            "fileUrl" to fileDto.fileUrl,
            "fileName" to fileDto.orgFileName,
            "fileSize" to fileDto.fileSize
        )
    }
}
```

### 4. Download File

```kotlin
@GetMapping("/download/{filePath}")
suspend fun downloadFile(@PathVariable filePath: String): ServerResponse {
    val dataBufferFlow = reactiveUploader.getObject(
        fullPath = "/var/app/uploads/documents/$filePath",
        bucketName = "" // Empty for local filesystem
    )

    return ServerResponse.ok()
        .contentType(MediaType.APPLICATION_OCTET_STREAM)
        .header("Content-Disposition", "attachment; filename=\"$filePath\"")
        .body(dataBufferFlow)
}
```

### 5. Delete File

```kotlin
@DeleteMapping("/delete")
suspend fun deleteFile(@RequestBody fileDto: AttachedFileDto): Map<String, Boolean> {
    val deleted = reactiveUploader.deleteFile(fileDto)
    return mapOf("deleted" to deleted)
}
```

### 6. Upload Base64 Encoded File

```kotlin
import com.idrsys.reactive.upload.Base64DecodedFilePart

@PostMapping("/upload-base64")
suspend fun uploadBase64(@RequestBody request: Base64UploadRequest): AttachedFileDto {
    val filePart = Base64DecodedFilePart.fromBase64(
        base64Content = request.base64Data,
        fileName = request.fileName
    )

    return reactiveUploader.upload(filePart, MyUploadType.DOCUMENT)
}

data class Base64UploadRequest(
    val base64Data: String,
    val fileName: String
)
```

---

## File Upload - AWS S3

### 1. Configuration

```yaml
comm-on:
  reactive:
    upload:
      enabled: true
      upload-root: my-app-files  # S3 key prefix
      sub-paths:
        key1: 저장path
        key2: 저장path
      uploader-type: s3
      s3:
        region: ap-northeast-2
        access-key: AKIAIOSFODNN7EXAMPLE  # Optional
        secret-key: wJalrXUtnFEMI/K7MDENG/bPxRfiCYEXAMPLEKEY  # Optional
        endpoint-url: https://s3.custom-domain.com  # Optional
```

### 2. Define S3 Upload Type

```kotlin
enum class S3UploadType : UploadType {
    PUBLIC_IMAGE {
        override val name = "public-image"
        override val bucketName = "my-app-public"
        override val bucketNameWithDelimeter = "my-app-public/"
        override val savedPath = "images"
        override val isSecureBucket = false  // Public bucket
    },
    PRIVATE_DOCUMENT {
        override val name = "private-document"
        override val bucketName = "my-app-private"
        override val bucketNameWithDelimeter = "my-app-private/"
        override val savedPath = "documents"
        override val isSecureBucket = true  // Private bucket
    }
}
```

### 3. Upload to S3

```kotlin
@PostMapping("/upload-to-s3")
suspend fun uploadToS3(@RequestPart("file") filePart: FilePart): AttachedFileDto {
    // Upload to public bucket with public-read ACL
    val fileDto = reactiveUploader.upload(filePart, S3UploadType.PUBLIC_IMAGE)

    // fileDto.fileUrl will contain the S3 object URL
    // e.g., "my-app-files/images/uuid_timestamp_filename.jpg"

    return fileDto
}
```

### 4. Download from S3

```kotlin
@GetMapping("/download-from-s3")
suspend fun downloadFromS3(
    @RequestParam key: String,
    @RequestParam bucket: String
): ServerResponse {
    val dataBufferFlow = reactiveUploader.getObject(
        fullPath = key,
        bucketName = bucket
    )

    return ServerResponse.ok()
        .contentType(MediaType.APPLICATION_OCTET_STREAM)
        .body(dataBufferFlow)
}
```

### 5. Using AWS Default Credentials

If you omit `access-key` and `secret-key`, the library uses AWS default credentials chain:

```yaml
comm-on:
  reactive:
    upload:
      enabled: true
      upload-root: my-app-files
      uploader-type: s3
      s3:
        region: ap-northeast-2
        # No access-key and secret-key - uses default credentials
```

The default credentials chain checks:
1. Environment variables (AWS_ACCESS_KEY_ID, AWS_SECRET_ACCESS_KEY)
2. Java system properties
3. Web identity token from AWS STS
4. EC2 instance profile credentials
5. ECS container credentials

---

## JWT Authentication

### 1. Configuration

```yaml
comm-on:
  reactive:
    webflux-config:
      enabled: true

jwt:
  secretkey: your-secret-key-at-least-256-bits-long
```

### 2. Using @JwtAuthorization Annotation

```kotlin
import com.idrsys.web.jwt.JwtAuthenticationUser
import com.idrsys.web.jwt.JwtAuthorization

@RestController
@RequestMapping("/api/users")
class UserController {

    @GetMapping("/me")
    suspend fun getCurrentUser(
        @JwtAuthorization user: JwtAuthenticationUser
    ): Map<String, Any> {
        return mapOf(
            "userId" to user.userId,
            "username" to user.username,
            "email" to user.email,
            "roles" to user.roles
        )
    }

    @PostMapping("/profile")
    suspend fun updateProfile(
        @JwtAuthorization user: JwtAuthenticationUser,
        @RequestBody profile: ProfileUpdateRequest
    ): ProfileResponse {
        // user object is automatically extracted from JWT token in cookies
        return profileService.updateProfile(user.userId, profile)
    }
}
```

### 3. JWT Token in Cookies

The JWT token is expected in a cookie named `accessToken`:

```http
GET /api/users/me HTTP/1.1
Host: example.com
Cookie: accessToken=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### 4. Manual JWT Token Validation

```kotlin
import com.idrsys.web.jwt.JwtProvider

@Service
class AuthService(
    private val jwtProvider: JwtProvider
) {

    suspend fun validateToken(token: String): Boolean {
        return try {
            jwtProvider.validateToken(token)
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun extractUserId(token: String): String {
        val claims = jwtProvider.getClaims(token)
        return claims.subject
    }
}
```

---

## Exception Handling

### 1. Configuration

```yaml
comm-on:
  reactive:
    exception-handler:
      enabled: true
```

### 2. Automatic Exception Handling

Once enabled, all exceptions are automatically handled and returned as RFC 9457 ProblemDetail responses:

```kotlin
@RestController
class ProductController {

    @GetMapping("/products/{id}")
    suspend fun getProduct(@PathVariable id: Long): Product {
        // If product not found, throw exception
        return productRepository.findById(id)
            ?: throw IllegalArgumentException("Product not found: $id")
    }
}
```

Response (400 BAD_REQUEST):
```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Product not found: 123",
  "instance": "/products/123",
  "timestamp": "2025-11-04T10:30:00Z"
}
```

### 3. Custom Exception with Error Code

```kotlin
import com.idrsys.web.exception.UserDefinedException

class InsufficientStockException(
    message: String,
    val productId: Long,
    val requestedQty: Int,
    val availableQty: Int
) : UserDefinedException(message, "INSUFFICIENT_STOCK")

@PostMapping("/orders")
suspend fun createOrder(@RequestBody order: OrderRequest): OrderResponse {
    val product = productRepository.findById(order.productId)
        ?: throw IllegalArgumentException("Product not found")

    if (product.stock < order.quantity) {
        throw InsufficientStockException(
            message = "Not enough stock for product ${product.name}",
            productId = product.id,
            requestedQty = order.quantity,
            availableQty = product.stock
        )
    }

    return orderService.createOrder(order)
}
```

Response (500 INTERNAL_SERVER_ERROR):
```json
{
  "type": "about:blank",
  "title": "Internal Server Error",
  "status": 500,
  "detail": "Not enough stock for product Laptop",
  "instance": "/orders",
  "errorCode": "INSUFFICIENT_STOCK",
  "timestamp": "2025-11-04T10:30:00Z"
}
```

### 4. Validation Errors

```kotlin
import jakarta.validation.Valid
import jakarta.validation.constraints.*

data class UserRegistrationRequest(
    @field:NotBlank(message = "Username is required")
    @field:Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    val username: String,

    @field:Email(message = "Invalid email format")
    val email: String,

    @field:Min(value = 18, message = "Age must be at least 18")
    val age: Int
)

@PostMapping("/register")
suspend fun register(@Valid @RequestBody request: UserRegistrationRequest): UserResponse {
    return userService.register(request)
}
```

Response for validation failure (400 BAD_REQUEST):
```json
{
  "type": "about:blank",
  "title": "Bad Request",
  "status": 400,
  "detail": "Validation failed for object='userRegistrationRequest'",
  "instance": "/register",
  "fieldErrors": [
    {
      "field": "username",
      "rejectedValue": "ab",
      "message": "Username must be between 3 and 50 characters"
    },
    {
      "field": "email",
      "rejectedValue": "invalid-email",
      "message": "Invalid email format"
    }
  ],
  "timestamp": "2025-11-04T10:30:00Z"
}
```

### 5. Using ProblemDetail Extensions

```kotlin
import com.idrsys.reactive.exception.withProperty
import com.idrsys.reactive.exception.withProperties
import org.springframework.http.ProblemDetail
import org.springframework.web.server.ServerWebExchange

@RestControllerAdvice
class CustomExceptionHandler {

    @ExceptionHandler(CustomBusinessException::class)
    suspend fun handleCustomException(
        ex: CustomBusinessException,
        exchange: ServerWebExchange
    ): ProblemDetail {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.message!!)
            .withProperty("errorCode", ex.errorCode)
            .withProperty("correlationId", ex.correlationId)
            .withProperties(mapOf(
                "userId" to ex.userId,
                "action" to ex.action
            ))
    }
}
```

---

## Complete Example: File Upload with Excel Download

```kotlin
@RestController
@RequestMapping("/api/attachments")
class AttachmentController(
    private val reactiveUploader: ReactiveUploader,
    private val attachmentRepository: AttachmentRepository
) {

    // Upload file
    @PostMapping("/upload")
    suspend fun uploadAttachment(
        @JwtAuthorization user: JwtAuthenticationUser,
        @RequestPart("file") filePart: FilePart,
        @RequestParam uploadType: String
    ): AttachedFileDto {
        val type = when (uploadType) {
            "document" -> MyUploadType.DOCUMENT
            "image" -> MyUploadType.PROFILE_IMAGE
            else -> throw IllegalArgumentException("Invalid upload type: $uploadType")
        }

        val fileDto = reactiveUploader.upload(filePart, type)

        // Save to database
        attachmentRepository.save(
            Attachment(
                userId = user.userId,
                fileDto = fileDto,
                uploadedAt = LocalDateTime.now()
            )
        )

        return fileDto
    }

    // Download all attachments as Excel
    @GetMapping("/export")
    suspend fun exportAttachments(
        @JwtAuthorization user: JwtAuthenticationUser
    ): ServerResponse {
        val attachments = attachmentRepository.findByUserId(user.userId)

        return excelOk(attachments, Attachment::class, "my-attachments.xlsx")
    }

    // Download specific file
    @GetMapping("/download/{id}")
    suspend fun downloadAttachment(
        @JwtAuthorization user: JwtAuthenticationUser,
        @PathVariable id: Long
    ): ServerResponse {
        val attachment = attachmentRepository.findById(id)
            ?: throw IllegalArgumentException("Attachment not found: $id")

        if (attachment.userId != user.userId) {
            throw IllegalStateException("Unauthorized access to attachment")
        }

        val dataBufferFlow = reactiveUploader.getObject(
            fullPath = attachment.fileDto.filePath!!,
            bucketName = attachment.fileDto.uploadType?.bucketName ?: ""
        )

        return ServerResponse.ok()
            .contentType(MediaType.parseMediaType(attachment.fileDto.mimeType ?: "application/octet-stream"))
            .header("Content-Disposition", "attachment; filename=\"${attachment.fileDto.orgFileName}\"")
            .body(dataBufferFlow)
    }
}
```

---

## Notes

- All examples use Kotlin suspend functions for non-blocking operations
- Make sure to enable the required features in `application.yml`
- JWT authentication requires the `jwt.secretkey` property
- For S3 uploads, ensure your AWS credentials have proper S3 permissions
- Exception handling is automatic once enabled - no additional code required
