package com.cryptguard.vault.controller;

import com.cryptguard.vault.dto.UserProfileResponse;
import com.cryptguard.vault.security.CustomUserDetails;
import com.cryptguard.vault.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "*", maxAge = 3600)
public class UserController {

    private final AuthService authService;

    public UserController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/profile")
    public ResponseEntity<UserProfileResponse> getProfile(Authentication authentication) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        UserProfileResponse response = authService.getProfile(userDetails.getUserId());
        return ResponseEntity.ok(response);
    }
}
