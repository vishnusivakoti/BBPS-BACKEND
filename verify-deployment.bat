@echo off
echo ========================================
echo BBPS API Verification Script
echo ========================================
echo.

set BASE_URL=http://localhost:8080/api/v1/billavenue

echo [1/3] Testing Health Check...
curl -s %BASE_URL%/health
echo.
echo.

echo [2/3] Testing Biller Info API...
curl -s %BASE_URL%/test/biller-info
echo.
echo.

echo [3/3] Testing Bill Fetch API...
curl -s %BASE_URL%/test/bill-fetch/POCK00000NATDZ/8004480444
echo.
echo.

echo ========================================
echo Verification Complete
echo ========================================
echo.
echo If all tests passed, your deployment is successful!
echo.
pause
