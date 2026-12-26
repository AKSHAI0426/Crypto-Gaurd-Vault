package com.cryptguard.vault.controller;

import com.cryptguard.vault.dto.*;
import com.cryptguard.vault.security.CustomUserDetails;
import com.cryptguard.vault.service.AuthService;
import com.cryptguard.vault.service.VaultService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {

    private final AuthService authService;
    private final VaultService vaultService;

    public AuthController(AuthService authService, VaultService vaultService) {
        this.authService = authService;
        this.vaultService = vaultService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserProfileResponse> register(@Valid @RequestBody RegisterRequest request) {
        UserProfileResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        AuthResponse response = authService.refresh(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            Authentication authentication,
            @RequestBody(required = false) LogoutRequest request
    ) {
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails userDetails) {
            authService.logout(userDetails.getUserId(), userDetails.getSessionIdentifier(), request);
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/crypto-params")
    public ResponseEntity<CryptoParamsResponse> getCryptoParams() {
        CryptoParamsResponse response = vaultService.getCryptoParams();
        return ResponseEntity.ok(response);
    }
}
