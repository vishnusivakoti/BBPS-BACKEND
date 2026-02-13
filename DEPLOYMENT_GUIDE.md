# BBPS Deployment Guide - UAT Environment

## ✅ Configuration Verified
All credentials are correctly configured in `application.properties`:
- Institute ID: AF67
- Access Code: AVFL66ME88JW49OUVD
- Working Key: 727CF21CD4517F023C4FF931032BDB04
- Agent ID (AGT): CC01CC01513515340681
- Base URL: https://stgapi.billavenue.com/billpay

## Pre-Deployment Steps

### 1. Get Server IP Address
Run the provided script:
```bash
get-server-ip.bat
```
**Share the Public IP address with BillAvenue for whitelisting**

### 2. Build the Application
```bash
mvn clean package
```

### 3. Verify Build
Check that JAR file is created:
```
target/billavenue-integration-1.0.0.jar
```

## Deployment Steps

### Option 1: Run with Maven (Development)
```bash
mvn spring-boot:run
```

### Option 2: Run JAR (Production)
```bash
java -jar target/billavenue-integration-1.0.0.jar
```

### Option 3: Run as Windows Service
```bash
java -jar target/billavenue-integration-1.0.0.jar --spring.profiles.active=prod
```

## Post-Deployment Testing

### 1. Health Check
```bash
curl http://localhost:8080/api/v1/billavenue/health
```

Expected Response:
```json
{
  "success": true,
  "message": "BillAvenue Integration Service is running",
  "data": "BillAvenue Integration Service is running",
  "error": null
}
```

### 2. Test Biller Info API
```bash
curl http://localhost:8080/api/v1/billavenue/test/biller-info
```

### 3. Test Bill Fetch API
```bash
curl http://localhost:8080/api/v1/billavenue/test/bill-fetch/POCK00000NATDZ/8004480444
```

## Important Notes

### ✅ Already Implemented:
1. **POST Method**: All APIs use POST with form data
2. **Request ID Format**: Correctly generates 35-char ID with format `<27 random><YDDDhhmm>`
3. **Encryption**: AES-128 CBC with provided working key
4. **Form Parameters**: accessCode, requestId, encRequest, ver, instituteId
5. **Agent ID**: CC01CC01513515340681 for AGT channel

### ⚠️ Important Requirements:
1. **IP Whitelisting**: Share your server IP with BillAvenue
2. **Biller Info First**: Always call Biller Info API before Bill Fetch
3. **Rate Limit**: Maximum 15 Biller Info API calls per 24 hours
4. **Dynamic Device Info**: Don't use static values in production

### 🚫 UAT Limitations:
- Deposit Query API not available (production only)
- Wallet functionality not enabled

## API Endpoints Available

### Biller Info API:
- `GET /api/v1/billavenue/biller-info/{billerId}`
- `GET /api/v1/billavenue/test/biller-info`

### Bill Fetch API:
- `POST /api/v1/billavenue/bill-fetch`
- `GET /api/v1/billavenue/test/bill-fetch/{billerId}/{customerId}`

### Health Check:
- `GET /api/v1/billavenue/health`

## Monitoring

### Check Logs:
```bash
tail -f logs/billavenue.log
```

### Log Locations:
- Console: INFO level
- File: `logs/billavenue.log` (DEBUG level)

## Troubleshooting

### Issue: Connection Refused
**Solution**: Ensure your IP is whitelisted by BillAvenue

### Issue: Encryption Error
**Solution**: Verify working key and IV in application.properties

### Issue: Invalid Request ID
**Solution**: Request ID generator is already implemented correctly

### Issue: 401 Unauthorized
**Solution**: Verify accessCode and instituteId

## Support Contacts

**BillAvenue Support**: Contact for IP whitelisting and API issues

## Next Steps After UAT

1. Test all APIs thoroughly in UAT
2. Implement front-end as per BBPS/NPCI guidelines
3. Download and integrate UI kits:
   - WEB: https://links.avenues.info/downloads/WEB_Application_02-01-2026.zip
   - MOB: https://links.avenues.info/downloads/MOB_Application_02-01-2026.zip
4. Request production credentials
5. Update application.properties for production
6. Deploy to production environment

## Production Checklist

- [ ] UAT testing completed
- [ ] Front-end compliance verified
- [ ] Production credentials received
- [ ] Production IP whitelisted
- [ ] Configuration updated for production
- [ ] Security audit completed
- [ ] Monitoring setup
- [ ] Backup strategy in place
- [ ] Rollback plan ready

## Configuration for Production

When moving to production, update:
```properties
billavenue.base-url=https://api.billavenue.com/billpay
# Update other credentials as provided by BillAvenue
```

---

**Status**: ✅ Ready for UAT Deployment
**Last Updated**: 2025-01-02
