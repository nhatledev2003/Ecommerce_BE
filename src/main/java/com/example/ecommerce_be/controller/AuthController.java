package com.example.ecommerce_be.controller;

import com.example.ecommerce_be.dto.LoginRequest;
import com.example.ecommerce_be.dto.RegisterRequest;
import com.example.ecommerce_be.model.AuthProvider;
import com.example.ecommerce_be.model.Staff;
import com.example.ecommerce_be.model.User;
import com.example.ecommerce_be.repository.UserRepository;
import com.example.ecommerce_be.service.StaffService;
import com.example.ecommerce_be.service.UserService;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController

@RequestMapping("/api/auth")

@Slf4j
public class AuthController {

    @Autowired
    private StaffService staffService;
    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;




    @Autowired
    private  GoogleIdTokenVerifier verifier;



    @PostMapping("/google")
    public ResponseEntity<?> loginWithGoogle(HttpServletRequest request, HttpSession session) throws GeneralSecurityException, IOException, IllegalAccessException {
        String token = getTokenFromRequest(request);

        GoogleIdToken idToken = verifier.verify(token);
        if (idToken == null) {
            throw new IllegalAccessException("Invalid id_token");
        }

        GoogleIdToken.Payload payload = idToken.getPayload();
        String email = payload.getEmail();
        String name = (String) payload.get("name");
        String picture = (String) payload.get("picture");
        String googleId = payload.getSubject();

        // Check if the user exists
        Optional<User> existingUser = userRepository.findByEmail(email);

        User user;
        if (existingUser.isPresent()) {
            user = existingUser.get();
        } else {
            // Create a new user
            user = new User();
            user.setEmail(email);
            user.setFullName(name);
            user.setAvatar(picture);
            user.setProvider(AuthProvider.GOOGLE);
            user.setProviderId(googleId);
            user.setStatus(true);
            userRepository.save(user);
        }

        // Store user in session
        session.setAttribute("user", user);

        session.setAttribute("userId", user.getId());
        session.setAttribute("type", "user");

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Login successful");
        response.put("method","Login with google");
        response.put("username", user.getUsername());
        response.put("email", user.getEmail());

        return ResponseEntity.ok(response);
    }

    private String getTokenFromRequest(HttpServletRequest request) throws IllegalAccessException {
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            throw new IllegalAccessException("Authorization Bearer format invalid.");
        }
        return token.substring(7);
    }
    @PostMapping("/admin/login")
    public ResponseEntity<?> loginAdmin(@RequestBody LoginRequest request, HttpSession session) {
        try {
            Staff staff = staffService.login(request);

            // Store user info in session
            session.setAttribute("userId", staff.getId());
            session.setAttribute("type", "staff");

            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Login successful");
            response.put("username", staff.getUsername());
            response.put("email", staff.getEmail());
            response.put("role", staff.getRole());

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "error");
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) throws MessagingException {
        try {
            User user = userService.register(request);
            return ResponseEntity.ok(user);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "error");
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }
    @PostMapping("/reset")
    public ResponseEntity<?> requiredResetPassword(@RequestParam("email") String email) {
        userService.requestResetPassword(email);
        return ResponseEntity.ok("Reset password otp sent to your email");
    }
    @PostMapping("/reset/verify")
    public ResponseEntity<?> verifyResetPassword(@RequestParam("token") String token) {
        boolean verified = userService.verifyResetToken(token);
        if (verified) {
            return ResponseEntity.ok("Account verified successfully! Can now reset password");
        } else {
            return ResponseEntity.badRequest().body("Verification failed. Token may be invalid or expired.");
        }
    }
    @PutMapping("/resetpass")
    public ResponseEntity<?> resetPassword(@RequestParam("email") String email, @RequestParam("password") String password) {
        userService.resetPassword(password, email);
        return ResponseEntity.ok("Password reset successfully");
    }
    @GetMapping("/verify")
    public ResponseEntity<?> verifyUser(@RequestParam("token") String token) {
        boolean verified = userService.verifyUser(token);

        if (verified) {
            return ResponseEntity.ok("Account verified successfully!");
        } else {
            return ResponseEntity.badRequest().body("Verification failed. Token may be invalid or expired.");
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request,HttpSession session) {
        try {
            User user = userService.login(request);

            // Store user info in session
            session.setAttribute("userId", user.getId());
            session.setAttribute("type", "user");

            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Login successful");
            response.put("username", user.getUsername());
            response.put("email", user.getEmail());

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "error");
            errorResponse.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }

    @GetMapping("/check-session")
    public ResponseEntity<?> checkSession(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            Long userId = (Long) session.getAttribute("userId");
            if (userId != null) {
                return ResponseEntity.ok(Map.of("message", "Session is active"));
            }
        }
        return ResponseEntity.ok(Map.of("message", "Session is not active"));
    }
} 
        