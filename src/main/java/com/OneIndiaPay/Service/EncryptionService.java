package com.OneIndiaPay.Service;



import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.DecoderException;
import org.apache.commons.codec.binary.Hex;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Slf4j
@Service
public class EncryptionService {
    
    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/CBC/PKCS5Padding";
    
    /**
     * Encrypt plain text using AES-128 CBC
     * @param plainText - Data to encrypt
     * @param workingKey - Working key (will be MD5 hashed)
     * @param iv - Initialization Vector (not used, fixed IV is used)
     * @return Encrypted data in hex format
     */
    public String encrypt(String plainText, String workingKey, String iv) {
        try {
            log.debug("Starting encryption...");
            log.debug("Plain text length: {}", plainText.length());
            
            // MD5 hash the working key and convert to bytes
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] keyBytes = md.digest(workingKey.getBytes(StandardCharsets.UTF_8));
            
            // Fixed IV as per BillAvenue specification
            byte[] ivBytes = new byte[]{0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 
                                        0x08, 0x09, 0x0a, 0x0b, 0x0c, 0x0d, 0x0e, 0x0f};
            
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
            
        } catch (Exception e) {
            log.error("Encryption failed", e);
            throw new RuntimeException("Encryption failed: " + e.getMessage(), e);
        }
    }
    
    /**
     * Decrypt encrypted text using AES-128 CBC
     * @param encryptedText - Encrypted data in hex format
     * @param workingKey - Working key (will be MD5 hashed)
     * @param iv - Initialization Vector (not used, fixed IV is used)
     * @return Decrypted plain text
     */
    public String decrypt(String encryptedText, String workingKey, String iv) {
        try {
            log.debug("Starting decryption...");
            log.debug("Encrypted text length: {}", encryptedText.length());
            
            // MD5 hash the working key and convert to bytes
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] keyBytes = md.digest(workingKey.getBytes(StandardCharsets.UTF_8));
            
            // Fixed IV as per BillAvenue specification
            byte[] ivBytes = new byte[]{0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 
                                        0x08, 0x09, 0x0a, 0x0b, 0x0c, 0x0d, 0x0e, 0x0f};
            
            // Decode hex encrypted text to bytes
            byte[] encryptedBytes = Hex.decodeHex(encryptedText.toCharArray());
            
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