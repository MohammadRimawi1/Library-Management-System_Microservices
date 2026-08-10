package com.exalt.identity.controllers;

import com.exalt.identity.dto.LoginDTO;
import com.exalt.identity.dto.RegisterDTO;
import com.exalt.identity.models.users.User;
import com.exalt.identity.services.UserServices;
import com.exalt.identity.util.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * a controller handling registration and login
 * @author Mohammad Rimawi
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserServices userServices; // defines user services

    /**
     * constructor injection
     * @param userServices
     */
    public AuthController(UserServices userServices) {
        this.userServices = userServices;
    }

    /**
     * a method for registering for your account
     * @param request
     * @return
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@Valid @RequestBody RegisterDTO request) {
        User user = userServices.register(request);
        return ResponseEntity.status(201).body(ApiResponse.success(201, Map.of("email", user.getEmail(), "role", user.getRole())));
    }

    /**
     * a method for logging in ur account
     * @param request
     * @return
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody LoginDTO request) {
        String token = userServices.login(request);
        return ResponseEntity.ok(ApiResponse.success(200, Map.of("token", token)));
    }
}