# BBPS BillAvenue Integration Service

This Spring Boot application integrates with BillAvenue's Bharat Bill Payment System (BBPS) APIs for bill information retrieval and bill fetching.

## Features

- **Biller Info API**: Fetch biller master data including payment modes, channels, and input parameters
- **Bill Fetch API**: Retrieve bill details for customers
- **AES-128 CBC Encryption**: Secure request/response encryption
- **XML Support**: Full JAXB XML marshalling/unmarshalling
- **Error Handling**: Comprehensive exception handling with proper error responses

## Technology Stack

- Java 17
- Spring Boot 3.2.0
- Maven
- JAXB for XML processing
- Apache Commons Codec for encryption
- Lombok for boilerplate reduction

## Project Structure

```
src/main/java/com/OneIndiaPay/
├── config/
│   ├── BillAvenueConfig.java          # Configuration properties
│   └── RestTemplateConfig.java        # HTTP client configuration
├── controller/
│   ├── BillerInfoController.java      # Biller Info endpoints
│   └── BillFetchController.java       # Bill Fetch endpoints
├── dto/
│   ├── BillerInfoRequest.java         # Biller Info request DTO
│   ├── BillerInfoResponse.java        # Biller Info response DTO
│   ├── BillFetchRequest.java          # Bill Fetch request DTO
│   ├── BillFetchResponse.java         # Bill Fetch response DTO
│   ├── ApiResponse.java               # Generic API response wrapper
│   └── BillAvenueApiResponse.java     # BillAvenue API wrapper
├── Service/
│   ├── BillerInfoService.java         # Biller Info business logic
│   ├── BillFetchService.java          # Bill Fetch business logic
│   ├── EncryptionService.java         # AES encryption/decryption
│   └── RequestIdGenerator.java        # Unique request ID generation
├── exception/
│   ├── BillAvenueException.java       # Custom exception
│   └── GlobalExceptionHandler.java    # Global exception handler
└── BbpsApplication.java               # Main application class
```

## Configuration

Update `src/main/resources/application.properties`:

```properties
# BillAvenue Configuration
billavenue.agent-id=CC01CC01513515340681
billavenue.access-code=AVFL66ME88JW49OUVD
billavenue.working-key=727CF21CD4517F023C4FF931032BDB04
billavenue.institute-id=AF67
billavenue.iv=000102030405060708090a0b0c0d0e0f
billavenue.base-url=https://stgapi.billavenue.com/billpay
```

## API Endpoints

### 1. Health Check
```
GET /api/v1/billavenue/health
```

### 2. Get Biller Information
```
GET /api/v1/billavenue/biller-info/{billerId}
```

**Path Parameters:**
- `billerId` (String, 14 chars): Unique biller identifier

**Example:**
```bash
curl -X GET http://localhost:8080/api/v1/billavenue/biller-info/OTME00005XXZ43
```

### 3. Test Biller Info (Hardcoded)
```
GET /api/v1/billavenue/test/biller-info
```

### 4. Fetch Bill
```
POST /api/v1/billavenue/bill-fetch
Content-Type: application/json
```

**Request Body:**
```json
{
  "agentId": "CC01CC01513515340681",
  "billerId": "POCK00000NATDZ",
  "agentDeviceInfo": {
    "ip": "103.108.7.127",
    "initChannel": "MOB",
    "mac": "A1-B2-C3-D4-E5-F6",
    "imei": "000000000000000",
    "os": "android",
    "app": "tripozo"
  },
  "customerInfo": {
    "customerMobile": "8004480444",
    "customerEmail": "customer@example.com"
  },
  "inputParams": {
    "input": [
      {
        "paramName": "MOBILE NUMBER",
        "paramValue": "8004480444"
      }
    ]
  }
}
```

### 5. Test Bill Fetch
```
GET /api/v1/billavenue/test/bill-fetch/{billerId}/{customerId}
```

## API Flow

### Biller Info API Flow
1. Create XML request with biller ID
2. Encrypt XML using AES-128 CBC
3. Generate unique request ID
4. Send POST request with form data (accessCode, encRequest, requestId, ver, instituteId)
5. Receive encrypted response
6. Decrypt response
7. Parse XML to Java object

### Bill Fetch API Flow
1. Create XML request with agent, customer, and biller details
2. Encrypt XML using AES-128 CBC
3. Generate unique request ID
4. Send POST request with form data
5. Receive encrypted response
6. Decrypt response
7. Parse XML to Java object

## Encryption Details

- **Algorithm**: AES-128 CBC
- **Key Size**: 128 bits (16 bytes)
- **IV Size**: 128 bits (16 bytes)
- **Padding**: PKCS5Padding
- **Encoding**: Hex encoding for encrypted data

## Important Validations

### Biller Info Request
- Biller ID must be exactly 14 alphanumeric characters
- Maximum 2000 biller IDs per request

### Bill Fetch Request
- Agent ID must be 20 characters
- Customer mobile must be 10 digits starting with [6789]
- Init channel must be one of: MOB, INT, AGT, INTB, MOBB, POS, ATM, BNKBRNCH, BSC, KIOSK, MPOS
- IP is mandatory if initChannel is INT
- MAC is mandatory if initChannel is INT
- IMEI, OS, App are mandatory if initChannel is MOB or MOBB

## Error Handling

The application handles various error scenarios:
- Validation errors (400 Bad Request)
- BillAvenue API errors (400 Bad Request)
- HTTP client errors (4xx)
- HTTP server errors (500 Internal Server Error)
- Encryption/Decryption errors (500 Internal Server Error)

## Running the Application

### Prerequisites
- Java 17 or higher
- Maven 3.6+

### Build
```bash
mvn clean install
```

### Run
```bash
mvn spring-boot:run
```

Or run the JAR:
```bash
java -jar target/billavenue-integration-1.0.0.jar
```

The application will start on `http://localhost:8080`

## Testing

### Using cURL

**Test Biller Info:**
```bash
curl -X GET http://localhost:8080/api/v1/billavenue/test/biller-info
```

**Get Specific Biller Info:**
```bash
curl -X GET http://localhost:8080/api/v1/billavenue/biller-info/BILAVAIRTEL001
```

**Test Bill Fetch:**
```bash
curl -X GET http://localhost:8080/api/v1/billavenue/test/bill-fetch/POCK00000NATDZ/8004480444
```

**Fetch Bill (POST):**
```bash
curl -X POST http://localhost:8080/api/v1/billavenue/bill-fetch \
  -H "Content-Type: application/json" \
  -d '{
    "agentId": "CC01CC01513515340681",
    "billerId": "POCK00000NATDZ",
    "agentDeviceInfo": {
      "ip": "103.108.7.127",
      "initChannel": "MOB",
      "imei": "000000000000000",
      "os": "android",
      "app": "tripozo"
    },
    "customerInfo": {
      "customerMobile": "8004480444",
      "customerEmail": "customer@example.com"
    },
    "inputParams": {
      "input": [
        {
          "paramName": "MOBILE NUMBER",
          "paramValue": "8004480444"
        }
      ]
    }
  }'
```

## Logging

Logs are written to:
- Console (INFO level)
- File: `logs/billavenue.log` (DEBUG level for com.billavenue package)

## Important Notes

1. **MDM API Limit**: Maximum 15 Biller Info API calls per Agent per 24 hours
2. **Sequence**: Always call Biller Info API before Bill Fetch/Payment/Validation
3. **Dynamic Device Info**: Agent device info should be dynamically generated, not static
4. **Awaited Transactions**: For pending transactions, hold customer funds and check status after 15 minutes

## Response Codes

- `000`: Success
- `001`: Validation/Business error
- Other codes: Refer to BillAvenue documentation

## Support

For issues or questions, refer to the BillAvenue API documentation or contact BillAvenue support.

## License

Proprietary - One India Pay
