package com.OneIndiaPay.Service;

import com.OneIndiaPay.dto.LoginRequest;
import com.OneIndiaPay.dto.LoginResponse;
import com.OneIndiaPay.dto.RegisterRequest;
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
public class AuthService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final FieldEncryptionService encryptionService;
    private final JwtService jwtService;
    
    @Transactional
    public LoginResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BillAvenueException("Email already registered");
        }
        
        if (userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new BillAvenueException("Phone number already registered");
        }
        
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEncryptedAadhaar(encryptionService.encrypt(request.getAadhaar()));
        user.setEncryptedPan(encryptionService.encrypt(request.getPan()));
        
        user = userRepository.save(user);
        
        String token = jwtService.generateToken(user.getEmail(), user.getId());
        
        log.info("User registered successfully: {}", user.getEmail());
        
        return new LoginResponse(token, user.getId(), user.getName(), user.getEmail());
    }
    
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BillAvenueException("Invalid email or password"));
        
        if (!user.getActive()) {
            throw new BillAvenueException("Account is inactive");
        }
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BillAvenueException("Invalid email or password");
        }
        
        String token = jwtService.generateToken(user.getEmail(), user.getId());
        
        log.info("User logged in successfully: {}", user.getEmail());
        
        return new LoginResponse(token, user.getId(), user.getName(), user.getEmail());
    }
}
