package com.OneIndiaPay.controller;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.codec.binary.Hex;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.OneIndiaPay.config.BillAvenueConfig;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/api/debug")
@RequiredArgsConstructor
public class DecryptionDebugController {
    
    private final BillAvenueConfig config;
    
    private static final String SAMPLE_ENCRYPTED = "538a1a10375cb60197c83b93c87179204a846680ffe764a9e616f3eead230c106379284777e9afdd05c0706a4abc411e4f33968278d1efb14f157928ac2339a17db06d06d8ec5a379b1687e8ca05108e3b67e22f832890811c05288196bbfe8db9fa71d12fbfcfcf150a1fe9b1a12045a6b3c4ab7e84c730dd670f4320be203f68bc44a03b8e74524cae4e0ac67693b5a30d882b912fee89f76e51b3b0c4c5396bc7bcc2f82f42d19cc1e953256dbc190f0ad730e47d8587137c2d808f24ed3edbb883e123df3f712aaa77b9fee31d53ffed9f2cb58424a87a935e8d3e8068bbff7285fbe0d6690dbf64662f614f4029a61911a3a20ac48cc223ef6521e5b580e7bddaa8a25130ff172d6c0bd2dfc14a1f7a8d19010f8bb520a1f1763c4f57abfc0b72a779e5cc155a3b74c2ee912989";
    
    @GetMapping("/config-info")
    public Map<String, Object> getConfigInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("workingKeyLength", config.getWorkingKey().length());
        info.put("ivLength", config.getIv().length());
        info.put("workingKeyFirst8", config.getWorkingKey().substring(0, 8) + "...");
        info.put("ivFirst8", config.getIv().substring(0, 8) + "...");
        return info;
    }
    
    @GetMapping("/test-all-decryptions")
    public Map<String, Object> testAllDecryptions() {
        Map<String, Object> results = new HashMap<>();
        
        results.put("encryptedData", SAMPLE_ENCRYPTED);
        results.put("encryptedLength", SAMPLE_ENCRYPTED.length());
        results.put("workingKeyLength", config.getWorkingKey().length());
        results.put("ivLength", config.getIv().length());
        
        // Method 1: Hex decoding
        try {
            String result = decryptHex(SAMPLE_ENCRYPTED);
            results.put("method1_hex", Map.of("success", true, "result", result));
        } catch (Exception e) {
            results.put("method1_hex", Map.of("success", false, "error", e.getMessage()));
        }
        
        // Method 2: Base64 decoding
        try {
            String result = decryptBase64(SAMPLE_ENCRYPTED);
            results.put("method2_base64", Map.of("success", true, "result", result));
        } catch (Exception e) {
            results.put("method2_base64", Map.of("success", false, "error", e.getMessage()));
        }
        
        // Method 3: Direct bytes (ISO-8859-1)
        try {
            String result = decryptDirectBytes(SAMPLE_ENCRYPTED);
            results.put("method3_directBytes", Map.of("success", true, "result", result));
        } catch (Exception e) {
            results.put("method3_directBytes", Map.of("success", false, "error", e.getMessage()));
        }
        
        // Method 4: URL decoded then hex
        try {
            String urlDecoded = java.net.URLDecoder.decode(SAMPLE_ENCRYPTED, StandardCharsets.UTF_8);
            String result = decryptHex(urlDecoded);
            results.put("method4_urlDecodedHex", Map.of("success", true, "result", result));
        } catch (Exception e) {
            results.put("method4_urlDecodedHex", Map.of("success", false, "error", e.getMessage()));
        }
        
        return results;
    }
    
    @PostMapping("/test-custom-encrypted")
    public Map<String, Object> testCustomEncrypted(@RequestBody Map<String, String> request) {
        String encrypted = request.get("encrypted");
        Map<String, Object> results = new HashMap<>();
        
        results.put("encryptedData", encrypted);
        results.put("encryptedLength", encrypted.length());
        
        // Try all methods
        try {
            results.put("method1_hex", Map.of("success", true, "result", decryptHex(encrypted)));
        } catch (Exception e) {
            results.put("method1_hex", Map.of("success", false, "error", e.getMessage()));
        }
        
        try {
            results.put("method2_base64", Map.of("success", true, "result", decryptBase64(encrypted)));
        } catch (Exception e) {
            results.put("method2_base64", Map.of("success", false, "error", e.getMessage()));
        }
        
        try {
            results.put("method3_directBytes", Map.of("success", true, "result", decryptDirectBytes(encrypted)));
        } catch (Exception e) {
            results.put("method3_directBytes", Map.of("success", false, "error", e.getMessage()));
        }
        
        return results;
    }
    
    private String decryptHex(String encryptedHex) throws Exception {
        log.info("[HEX] Step 1: Starting hex decryption");
        log.info("[HEX] Step 2: Decoding working key from hex");
        byte[] keyBytes = Hex.decodeHex(config.getWorkingKey().toCharArray());
        log.info("[HEX] Step 3: Key decoded, length: {}", keyBytes.length);
        
        log.info("[HEX] Step 4: Decoding IV from hex");
        byte[] ivBytes = Hex.decodeHex(config.getIv().toCharArray());
        log.info("[HEX] Step 5: IV decoded, length: {}", ivBytes.length);
        
        log.info("[HEX] Step 6: Decoding encrypted data from hex");
        byte[] encryptedBytes = Hex.decodeHex(encryptedHex.toCharArray());
        log.info("[HEX] Step 7: Encrypted data decoded, length: {}", encryptedBytes.length);
        
        log.info("[HEX] Step 8: Calling decrypt method");
        String result = decrypt(encryptedBytes, keyBytes, ivBytes);
        log.info("[HEX] Step 9: Decryption successful, result length: {}", result.length());
        return result;
    }
    
    private String decryptBase64(String encryptedBase64) throws Exception {
        log.info("[BASE64] Step 1: Starting base64 decryption");
        log.info("[BASE64] Step 2: Decoding working key from hex");
        byte[] keyBytes = Hex.decodeHex(config.getWorkingKey().toCharArray());
        log.info("[BASE64] Step 3: Key decoded, length: {}", keyBytes.length);
        
        log.info("[BASE64] Step 4: Decoding IV from hex");
        byte[] ivBytes = Hex.decodeHex(config.getIv().toCharArray());
        log.info("[BASE64] Step 5: IV decoded, length: {}", ivBytes.length);
        
        log.info("[BASE64] Step 6: Decoding encrypted data from base64");
        byte[] encryptedBytes = Base64.getDecoder().decode(encryptedBase64);
        log.info("[BASE64] Step 7: Encrypted data decoded, length: {}", encryptedBytes.length);
        
        log.info("[BASE64] Step 8: Calling decrypt method");
        String result = decrypt(encryptedBytes, keyBytes, ivBytes);
        log.info("[BASE64] Step 9: Decryption successful, result length: {}", result.length());
        return result;
    }
    
    private String decryptDirectBytes(String encryptedStr) throws Exception {
        log.info("[DIRECT] Step 1: Starting direct bytes decryption");
        log.info("[DIRECT] Step 2: Decoding working key from hex");
        byte[] keyBytes = Hex.decodeHex(config.getWorkingKey().toCharArray());
        log.info("[DIRECT] Step 3: Key decoded, length: {}", keyBytes.length);
        
        log.info("[DIRECT] Step 4: Decoding IV from hex");
        byte[] ivBytes = Hex.decodeHex(config.getIv().toCharArray());
        log.info("[DIRECT] Step 5: IV decoded, length: {}", ivBytes.length);
        
        log.info("[DIRECT] Step 6: Converting encrypted string to bytes (ISO-8859-1)");
        byte[] encryptedBytes = encryptedStr.getBytes(StandardCharsets.ISO_8859_1);
        log.info("[DIRECT] Step 7: Encrypted bytes length: {}", encryptedBytes.length);
        
        log.info("[DIRECT] Step 8: Calling decrypt method");
        String result = decrypt(encryptedBytes, keyBytes, ivBytes);
        log.info("[DIRECT] Step 9: Decryption successful, result length: {}", result.length());
        return result;
    }
    
    private String decrypt(byte[] encryptedBytes, byte[] keyBytes, byte[] ivBytes) throws Exception {
        log.info("[DECRYPT] Step 1: Creating SecretKeySpec");
        SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "AES");
        log.info("[DECRYPT] Step 2: SecretKeySpec created");
        
        log.info("[DECRYPT] Step 3: Creating IvParameterSpec");
        IvParameterSpec ivSpec = new IvParameterSpec(ivBytes);
        log.info("[DECRYPT] Step 4: IvParameterSpec created");
        
        log.info("[DECRYPT] Step 5: Getting Cipher instance (AES/CBC/PKCS5Padding)");
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        log.info("[DECRYPT] Step 6: Cipher instance obtained");
        
        log.info("[DECRYPT] Step 7: Initializing cipher in DECRYPT_MODE");
        cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);
        log.info("[DECRYPT] Step 8: Cipher initialized");
        
        log.info("[DECRYPT] Step 9: Performing doFinal on encrypted bytes (length: {})", encryptedBytes.length);
        byte[] decryptedBytes = cipher.doFinal(encryptedBytes);
        log.info("[DECRYPT] Step 10: doFinal completed, decrypted bytes length: {}", decryptedBytes.length);
        
        log.info("[DECRYPT] Step 11: Converting decrypted bytes to UTF-8 string");
        String result = new String(decryptedBytes, StandardCharsets.UTF_8);
        log.info("[DECRYPT] Step 12: Conversion complete, returning result");
        return result;
    }
}
