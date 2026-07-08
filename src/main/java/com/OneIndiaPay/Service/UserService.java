package com.OneIndiaPay.Service;

import com.OneIndiaPay.dto.RegisterRequest;
import com.OneIndiaPay.dto.UpdateUserRequest;
import com.OneIndiaPay.entity.User;
import com.OneIndiaPay.exception.BillAvenueException;
import com.OneIndiaPay.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final FieldEncryptionService encryptionService;

    public User getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BillAvenueException("User not found with ID: " + userId));
        
        // Decrypt PAN and Aadhaar before returning (only if not null/empty)
        if (user.getEncryptedPan() != null && !user.getEncryptedPan().isEmpty()) {
            try {
                user.setEncryptedPan(encryptionService.decrypt(user.getEncryptedPan()));
            } catch (Exception e) {
                user.setEncryptedPan("");
            }
        }
        if (user.getEncryptedAadhaar() != null && !user.getEncryptedAadhaar().isEmpty()) {
            try {
                user.setEncryptedAadhaar(encryptionService.decrypt(user.getEncryptedAadhaar()));
            } catch (Exception e) {
                user.setEncryptedAadhaar("");
            }
        }
        
        return user;
    }

    @Transactional
    public User updateUser(Long userId, UpdateUserRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BillAvenueException("User not found with ID: " + userId));

        user.setEncryptedAadhaar(encryptionService.encrypt(request.getAadhaar()));
        user.setEncryptedPan(encryptionService.encrypt(request.getPan()));

        user = userRepository.save(user);
        log.info("User updated successfully: {}", user.getEmail());
        
        // Decrypt before returning (only if not null/empty)
        if (user.getEncryptedPan() != null && !user.getEncryptedPan().isEmpty()) {
            try {
                user.setEncryptedPan(encryptionService.decrypt(user.getEncryptedPan()));
            } catch (Exception e) {
                user.setEncryptedPan("");
            }
        }
        if (user.getEncryptedAadhaar() != null && !user.getEncryptedAadhaar().isEmpty()) {
            try {
                user.setEncryptedAadhaar(encryptionService.decrypt(user.getEncryptedAadhaar()));
            } catch (Exception e) {
                user.setEncryptedAadhaar("");
            }
        }
        
        return user;
    }
}
