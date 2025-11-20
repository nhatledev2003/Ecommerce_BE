package com.example.ecommerce_be.service;

import com.example.ecommerce_be.dto.*;
import com.example.ecommerce_be.model.AuthProvider;
import com.example.ecommerce_be.model.ResetPassToken;
import com.example.ecommerce_be.model.User;
import com.example.ecommerce_be.model.VerificationToken;
import com.example.ecommerce_be.repository.ResetPassTokenRepository;
import com.example.ecommerce_be.repository.UserRepository;

import com.example.ecommerce_be.repository.VerificationTokenRepository;
import com.google.api.client.auth.openidconnect.IdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import jakarta.mail.MessagingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private ResetPassTokenRepository resetPassTokenRepository;
    @Autowired
    private VerificationTokenRepository tokenRepository;
    @Autowired
    private EmailService emailService;
    @Autowired
    private CloudinaryService cloudinaryService;
    // Email validation regex pattern
    private static final String EMAIL_PATTERN = "^[_A-Za-z0-9-\\+]+(\\.[_A-Za-z0-9-]+)*@" +
            "[A-Za-z0-9-]+(\\.[A-Za-z0-9]+)*(\\.[A-Za-z]{2,})$";

    public User register(RegisterRequest request) throws MessagingException {
        // Validate email format

        if (!Pattern.compile(EMAIL_PATTERN).matcher(request.getEmail()).matches()) {
            throw new RuntimeException("Invalid email format");
        }

        // Check if username or email already exists
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username is already taken!");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email is already in use!");
        }

        // Create new user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setAddress(request.getAddress());
        user.setFullName(request.getFullName());
        user.setStatus(false);

        User savedUser = userRepository.save(user);
        String token = generateVerificationToken();
        VerificationToken verificationToken = new VerificationToken(savedUser, token);
        tokenRepository.save(verificationToken);

        // Send verification email
        emailService.sendVerificationEmail(savedUser, token);


        return userRepository.save(user);
    }

    private String generateVerificationToken() {
        Random random = new Random();
        return String.format("%06d", random.nextInt(1000000));
    }

    public boolean verifyUser(String token) {
        Optional<VerificationToken> verificationTokenOptional = tokenRepository.findByToken(token);

        if (verificationTokenOptional.isEmpty()) {
            return false;
        }

        VerificationToken verificationToken = verificationTokenOptional.get();

        // Check if token is expired
        if (verificationToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            tokenRepository.delete(verificationToken);
            return false;
        }

        User user = verificationToken.getUser();
        user.setStatus(true);
        userRepository.save(user);

        // Delete used token
        tokenRepository.delete(verificationToken);

        return true;
    }
    private String generateResetPassToken() {
        Random random = new Random();
        return String.format("%06d", random.nextInt(1000000));
    }
    public User requestResetPassword(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));

        // Check if user already has a token and delete it
        resetPassTokenRepository.findByUser(user)
                .ifPresent(token -> resetPassTokenRepository.delete(token));

        // Generate new token
        String token = generateResetPassToken();
        ResetPassToken resetToken = new ResetPassToken(user, token);
        resetPassTokenRepository.save(resetToken);

        // Send verification email
        emailService.sendVerificationEmail(user, token);

        return user;
    }

    public User resetPassword(String password, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));

        user.setPassword(passwordEncoder.encode(password));
        return userRepository.save(user);
    }

    public boolean verifyResetToken(String token) {
        ResetPassToken resetToken = resetPassTokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid reset token"));

        // Check if token is expired
        if (resetToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            resetPassTokenRepository.delete(resetToken);
            throw new RuntimeException("Reset token has expired");
        }

        // Return user associated with token
        User user = resetToken.getUser();

        // Delete used token
        resetPassTokenRepository.delete(resetToken);

        return true;
    }


    public User login(LoginRequest request) {
        if (request.getUsernameOrEmail() == null || request.getUsernameOrEmail().trim().isEmpty()) {
            throw new RuntimeException("Username/Email cannot be empty");
        }

        String usernameOrEmail = request.getUsernameOrEmail().trim();
        log.info("Attempting login with: {}", usernameOrEmail);


        Optional<User> user = userRepository.findByUsername(usernameOrEmail);
        if (user.isEmpty()) {
            user = userRepository.findByEmail(usernameOrEmail);
        }

        if (user.isPresent()) {
            log.info("User found: {}", user.get().getUsername());
            if (passwordEncoder.matches(request.getPassword(), user.get().getPassword())) {
                if (user.get().getStatus()) {
                    return user.get();
                }
                throw new RuntimeException("User is not activated");
            } else {
                throw new RuntimeException("Invalid password");
            }
        }

        throw new RuntimeException("User not found with username/email: " + usernameOrEmail);
    }

    public List<User> getAllActiveUsers() {
        List<User> allUser = userRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
        List<User> activeUser = new ArrayList<User>();
        for (User user : allUser) {
            if (user.getStatus()) {
                activeUser.add(user);
            }
        }
        return activeUser;
    }

    public List<User> getAllDisableUsers() {
        List<User> allUser = userRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
        List<User> disableUser = new ArrayList<User>();
        for (User user : allUser) {
            if (!user.getStatus()) {
                disableUser.add(user);
            }
        }
        return disableUser;
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public User updateUser(Long id, UserDTO userDTO) {
        User user = getUserById(id);

        if (userDTO.getEmail() != null) {
            user.setEmail(userDTO.getEmail());
        }
        if (userDTO.getPhone() != null) {
            user.setPhone(userDTO.getPhone());
        }
        if (userDTO.getAddress() != null) {
            user.setAddress(userDTO.getAddress());
        }
        if (userDTO.getFullName() != null) {
            user.setFullName(userDTO.getFullName());
        }

        return userRepository.save(user);
    }

    public ResponseEntity<Map> enabledUser(Long id) {
        User user = getUserById(id);
        user.setStatus(true);
        userRepository.save(user);
        return ResponseEntity.ok().body(Map.of("user", user.getUsername(), "message", "User has been enabled"));
    }

    public ResponseEntity<Map> disableUser(Long id) {
        User user = getUserById(id);
        user.setStatus(false);
        userRepository.save(user);
        return ResponseEntity.ok().body(Map.of("user", user.getUsername(), "message", "User has been disabled"));
    }

    public User updateProfile(Long id, ProfileDTO profileDTO) {
        User user = getUserById(id);

        if (profileDTO.getEmail() != null) {
            user.setEmail(profileDTO.getEmail());
        }
        if (profileDTO.getPhone() != null) {
            user.setPhone(profileDTO.getPhone());
        }
        if (profileDTO.getAddress() != null) {
            user.setAddress(profileDTO.getAddress());
        }
        if (profileDTO.getFullName() != null) {
            user.setFullName(profileDTO.getFullName());
        }


        return userRepository.save(user);
    }

    public ResponseEntity<Map> uploadAvatar(Long id, MultipartFile file) {
        try {
            User user = getUserById(id);
            user.setAvatar(cloudinaryService.uploadFile(file, "Avatar"));
            userRepository.save(user);
            String data = user.getAvatar().toString();

            return ResponseEntity.ok().body(Map.of("user", user
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }


    }

    @Transactional
    public ResponseEntity<Map> deleteUser(Long id) {
        try {
            userRepository.deleteById(id);
            return ResponseEntity.ok().body(Map.of("message", "User has been deleted"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}