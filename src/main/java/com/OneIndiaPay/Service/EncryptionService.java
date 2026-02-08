package com.OneIndiaPay.Service;



import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.DecoderException;
import org.apache.commons.codec.binary.Hex;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Slf4j
@Service
public class EncryptionService {
    
    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/CBC/PKCS5Padding";
    
    /**
     * Encrypt plain text using AES-128 CBC
     * @param plainText - Data to encrypt
     * @param workingKey - 128-bit key in hex format (32 characters)
     * @param iv - Initialization Vector in hex format (32 characters)
     * @return Encrypted data in hex format
     */
    public String encrypt(String plainText, String workingKey, String iv) {
        try {
            log.debug("Starting encryption...");
            log.debug("Plain text length: {}", plainText.length());
            
            // Decode hex strings to bytes
            byte[] keyBytes = Hex.decodeHex(workingKey.toCharArray());
            byte[] ivBytes = Hex.decodeHex(iv.toCharArray());
            
            log.debug("Key bytes length: {}, IV bytes length: {}", keyBytes.length, ivBytes.length);
            
            // Create cipher components
            SecretKeySpec secretKey = new SecretKeySpec(keyBytes, ALGORITHM);
            IvParameterSpec ivSpec = new IvParameterSpec(ivBytes);
            
            // Initialize cipher for encryption
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec);
            
            // Encrypt
            byte[] encryptedBytes = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            String encryptedHex = Hex.encodeHexString(encryptedBytes);
            
            log.debug("Encryption successful. Encrypted length: {}", encryptedHex.length());
            return encryptedHex;
            
        } catch (DecoderException e) {
            log.error("Hex decoding failed. Check working key and IV format", e);
            throw new RuntimeException("Invalid hex format for key or IV", e);
        } catch (Exception e) {
            log.error("Encryption failed", e);
            throw new RuntimeException("Encryption failed: " + e.getMessage(), e);
        }
    }
    
    /**
     * Decrypt encrypted text using AES-128 CBC
     * @param encryptedText - Encrypted data in hex format
     * @param workingKey - 128-bit key in hex format
     * @param iv - Initialization Vector in hex format
     * @return Decrypted plain text
     */
    public String decrypt(String encryptedText, String workingKey, String iv) {
        try {
            log.debug("Starting decryption...");
            log.debug("Encrypted text length: {}", encryptedText.length());
            
            // Decode hex strings to bytes
            byte[] keyBytes = Hex.decodeHex(workingKey.toCharArray());
            byte[] ivBytes = Hex.decodeHex(iv.toCharArray());
            
            // Try hex decoding first, if fails, try direct byte conversion
            byte[] encryptedBytes;
            try {
                encryptedBytes = Hex.decodeHex(encryptedText.toCharArray());
                log.debug("Successfully decoded as hex");
            } catch (DecoderException e) {
                log.warn("Hex decoding failed, trying direct byte conversion");
                // If not hex, try treating as direct bytes (ISO-8859-1 preserves byte values)
                encryptedBytes = encryptedText.getBytes(StandardCharsets.ISO_8859_1);
            }
            
            log.debug("Encrypted bytes length: {}", encryptedBytes.length);
            
            // Create cipher components
            SecretKeySpec secretKey = new SecretKeySpec(keyBytes, ALGORITHM);
            IvParameterSpec ivSpec = new IvParameterSpec(ivBytes);
            
            // Initialize cipher for decryption
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);
            
            // Decrypt
            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);
            String decryptedText = new String(decryptedBytes, StandardCharsets.UTF_8);
            
            log.debug("Decryption successful. Decrypted length: {}", decryptedText.length());
            return decryptedText;
            
        } catch (Exception e) {
            log.error("Decryption failed", e);
            throw new RuntimeException("Decryption failed: " + e.getMessage(), e);
        }
    }
}